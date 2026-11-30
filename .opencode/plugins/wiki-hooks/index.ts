// Контур вики для OpenCode: оглавление на первом промпте, подсказка страницы перед правкой,
// напоминание на простое сессии. Скрипты рядом — те же, что были у Claude Code: плагин кормит их
// прежним JSON, поэтому вся логика (git, настройка хуков) живёт в проверенных скриптах.
import { spawn } from "node:child_process"
import { dirname, join } from "node:path"
import { fileURLToPath } from "node:url"

const here = dirname(fileURLToPath(import.meta.url))
const started = new Set<string>()
let root = process.cwd()

// Скрипты бывают медленными на большом репозитории (git), поэтому асинхронно: сервер OpenCode не
// должен ждать их в одиночку. Ответ — JSON хука или null, если скрипт молчит или упал.
function run(script: string, input: unknown) {
  return new Promise<any>((resolve) => {
    const proc = spawn("bash", [join(here, script)], {
      env: { ...process.env, AI_PLAYBOOK_ROOT: root },
    })
    let out = ""
    const timer = setTimeout(() => proc.kill(), 15_000)
    proc.stdout.on("data", (chunk) => (out += chunk))
    proc.on("error", () => {
      clearTimeout(timer)
      resolve(null)
    })
    proc.on("close", (code) => {
      clearTimeout(timer)
      if (code !== 0 || !out.trim()) return resolve(null)
      try {
        resolve(JSON.parse(out))
      } catch {
        resolve(null)
      }
    })
    proc.stdin.end(JSON.stringify(input))
  })
}

export default {
  id: "ai-playbook.wiki-hooks",
  async setup(ctx: any) {
    // Корень проекта берём у OpenCode, а в скрытом контуре `.opencode` — ссылка в `.custom`:
    // путь самого плагина может привести не туда.
    root = ctx.location?.directory ?? process.cwd()

    // Сессия без явного старта: первый промпт и есть старт. source всегда startup, поэтому
    // продолженная после перезапуска сессия один раз заново запомнит HEAD — лишних напоминаний
    // это не даёт: проверка на простое срабатывает не больше раза за сессию.
    await ctx.session.hook("prompt", async (event: any) => {
      if (started.has(event.sessionID)) return
      started.add(event.sessionID)
      const out = await run("wiki-toc.sh", { session_id: event.sessionID, source: "startup" })
      const text = out?.hookSpecificOutput?.additionalContext
      if (text) {
        try {
          await ctx.session.instructions.entry.put({
            sessionID: event.sessionID,
            key: "wiki-toc",
            value: text,
          })
        } catch {}
      }
    })

    // Перед правкой файла подсказываем страницу вики. Ключ один: подсказка заменяется, а не
    // копится за сессию; устаревшая строка на экране вреда не делает.
    await ctx.tool.hook("execute.before", async (event: any) => {
      const input = event.input as Record<string, unknown> | null
      const file = input?.filePath ?? input?.file_path ?? input?.path
      if (typeof file !== "string") return
      const out = await run("wiki-hint.sh", {
        session_id: event.sessionID,
        tool_name: event.tool,
        tool_input: { file_path: file },
      })
      const text = out?.hookSpecificOutput?.additionalContext
      if (text) {
        try {
          await ctx.session.instructions.entry.put({
            sessionID: event.sessionID,
            key: "wiki-hint",
            value: text,
          })
        } catch {}
      }
    })

    // Простой сессии = Stop-хук: один раз за сессию возвращаем агента дописать вики. Пока идёт
    // фоновая работа (shell, субагент), не мешаем — событие придёт снова после неё.
    await ctx.session.hook("experimental.idle", async (event: any) => {
      if (event.background?.length) return
      const out = await run("wiki-stop-check.sh", { session_id: event.sessionID })
      const reason = out?.decision === "block" ? out.reason : null
      if (reason) {
        try {
          await ctx.session.synthetic({ sessionID: event.sessionID, text: reason })
        } catch {}
      }
    })
  },
}
