package com.termux.zerocore.aidebug

/**
 * API documentation embedded in GET / and GET /api discovery responses.
 * Structured for external AI (JSON) and human browsers (HTML via ?format=html).
 */
object ZtAiDebugApiDocs {

    const val DOCS_VERSION = 5
    val LANGUAGES = listOf("en")

    data class DocLocale(
        val title: String,
        val subtitle: String,
        val overview: String,
        val securityTitle: String,
        val securityBullets: List<String>,
        val userSetupTitle: String,
        val userSetupSteps: List<String>,
        val authTitle: String,
        val authMethods: List<String>,
        val workflowTitle: String,
        val workflowSteps: List<String>,
        val endpointsTitle: String,
        val endpoints: List<Map<String, String>>,
        val curlTitle: String,
        val curlExamples: List<Map<String, String>>,
        val errorsTitle: String,
        val errors: List<Map<String, String>>,
        val workstationNote: String,
        val forAiSummary: String
    )

    fun docLocale(port: Int, sampleIp: String, codePlaceholder: String): DocLocale {
        val base = "http://$sampleIp:$port"
        val q = "?code=$codePlaceholder"
        return DocLocale(
            title = "ZeroTermux External AI Debug API",
            subtitle = "Port $port · LAN JSON/HTTP · For Cursor and external AI agents",
            overview = "Runs on the user's ZeroTermux Android app. PC and phone must share the same LAN. " +
                "External AI can read terminal, run shell, logcat, screenshot, UI automation, system status, camera, SMS, contacts, phone, and files. " +
                "Rooted devices may enable Root full debug: su exec, network ADB, dumpsys, arbitrary path I/O. " +
                "Unlike ZT Workstation (port 19999, browser, no match code), this API (port $port) is for AI automation and requires a match code.",
            securityTitle = "Security (AI must follow — with or without Root)",
            securityBullets = listOf(
                "【CRITICAL】Match code grants AI full control of all data the app can access (terminal, screenshot, SMS, contacts, files, etc.).",
                "【Root extra risk】With Root full debug enabled, AI can run su, modify system, brick device, black screen, permanent data loss — irreversible.",
                "These warnings apply whether or not the device is rooted; Root only expands the blast radius.",
                "Use only when user explicitly enabled debug and provided the code; remind them to disable when done.",
                "Never commit match code to git, logs, screenshots, or public issues.",
                "Re-enabling the switch generates a new code; old code invalid immediately."
            ),
            userSetupTitle = "User setup (ask the user)",
            userSetupSteps = listOf(
                "Phone and PC on the same Wi‑Fi.",
                "ZeroTermux → Settings → enable External AI debug.",
                "In the detail section → tap the eye icon next to match code → confirm the risk dialog → read the 7-digit code.",
                "Provide LAN IP and match code to AI (e.g. $sampleIp + $codePlaceholder)."
            ),
            authTitle = "Authentication (required on every request)",
            authMethods = listOf(
                "Query param (recommended): $base/?code=$codePlaceholder",
                "HTTP header: ${ZtAiDebugMatchCodeHelper.HEADER_NAME}: $codePlaceholder",
                "POST /api/terminal/exec JSON: {\"code\":\"$codePlaceholder\",\"command\":\"...\",\"waitMs\":3000}",
                "Format: 7-digit number only (regex ^\\d{7}\$)"
            ),
            workflowTitle = "Recommended workflow (execute in order)",
            workflowSteps = listOf(
                "GET $base/$q — read this document",
                "GET $base/api/permissions$q — check feature permissions",
                "GET $base/api/info$q — device and version info",
                "GET $base/api/terminal/snapshot$q — current terminal transcript",
                "POST $base/api/terminal/exec$q — run shell commands",
                "GET $base/api/logs/logcat$q&lines=300 — logcat",
                "GET $base/api/screenshot$q — PNG screenshot (ZeroTermux should be foreground)",
                "GET $base/api/files/read$q&path=relative — read file under Termux \$HOME",
                "GET $base/api/llm/tools$q — list all agent tools",
                "POST $base/api/beautify/colors$q — set colors {\"font_color\":\"#00FF00\"}",
                "POST $base/api/beautify/clear$q — clear beautify (same as menu Clear Style)",
                "GET $base/api/containers$q — list multi-containers",
                "POST $base/api/containers/switch$q — switch container {container_id, restart_app?}",
                "POST $base/api/containers/delete$q — delete container {container_id, user_confirmed}",
                "POST $base/api/llm/tool$q — reset: {\"tool\":\"reset_zerotermux_beautify\",\"arguments\":{}}",
                "On permission denied: relay hint_for_user_en, then retry GET /api/permissions"
            ),
            endpointsTitle = "Endpoints (append ?code=match-code to all)",
            endpoints = endpointRows(),
            curlTitle = "curl examples (replace IP and CODE)",
            curlExamples = curlRows(base, codePlaceholder),
            errorsTitle = "Error handling",
            errors = errorRows(),
            workstationNote = "ZT Workstation port 19999 is for manual browser use without match code; this AI debug port is $port — do not confuse them.",
            forAiSummary = "You debug the user's Termux via ZeroTermux External AI Debug API. " +
                "Every request needs ?code=7-digit-match-code or header ${ZtAiDebugMatchCodeHelper.HEADER_NAME}. " +
                "Start with discovery and GET /api/permissions, then terminal/snapshot and terminal/exec. " +
                "On permission errors relay hint_for_user_en to the user. Remind user to disable the switch when done."
        )
    }

    private fun endpointRows(): List<Map<String, String>> {
        val codeNote = "needs ?code="
        return listOf(
            mapOf("method" to "GET", "path" to "/", "desc" to "Discovery + docs + permissions"),
            mapOf("method" to "GET", "path" to "/api/permissions", "desc" to "Runtime permission status"),
            mapOf("method" to "GET", "path" to "/api/info", "desc" to "Android/ZT version, battery, LAN IPs"),
            mapOf("method" to "GET", "path" to "/api/terminal/snapshot", "desc" to "Terminal text ?maxChars=12000"),
            mapOf("method" to "POST", "path" to "/api/terminal/exec", "desc" to "JSON {command, waitMs?}"),
            mapOf("method" to "GET", "path" to "/api/logs/logcat", "desc" to "?lines=300&filter=TAG"),
            mapOf("method" to "GET", "path" to "/api/crashes", "desc" to "Crash history list"),
            mapOf("method" to "GET", "path" to "/api/crashes/detail", "desc" to "?id= single crash detail"),
            mapOf("method" to "POST", "path" to "/api/crashes/delete", "desc" to "{id} delete one crash"),
            mapOf("method" to "POST", "path" to "/api/crashes/clear", "desc" to "Clear all crash history"),
            mapOf("method" to "GET", "path" to "/api/timer/status", "desc" to "Timer settings and runtime status"),
            mapOf("method" to "GET", "path" to "/api/screenshot", "desc" to "PNG screenshot ?source=auto|root|app"),
            mapOf("method" to "GET", "path" to "/api/root/status", "desc" to "Root/ADB status"),
            mapOf("method" to "POST", "path" to "/api/root/exec", "desc" to "su exec {command,timeoutMs?} (needs Root mode)"),
            mapOf("method" to "GET", "path" to "/api/system/status", "desc" to "System status (mem/disk/load)"),
            mapOf("method" to "GET", "path" to "/api/system/dumpsys", "desc" to "?service=activity (needs Root)"),
            mapOf("method" to "GET", "path" to "/api/system/packages", "desc" to "Installed packages (needs Root)"),
            mapOf("method" to "GET", "path" to "/api/system/processes", "desc" to "Process list (needs Root)"),
            mapOf("method" to "GET", "path" to "/api/system/getprop", "desc" to "?key= system property"),
            mapOf("method" to "POST", "path" to "/api/system/setprop", "desc" to "{key,value} setprop (needs Root)"),
            mapOf("method" to "GET", "path" to "/api/logs/dmesg", "desc" to "Kernel log ?lines= (needs Root)"),
            mapOf("method" to "GET", "path" to "/api/adb/status", "desc" to "ADB TCP port status"),
            mapOf("method" to "POST", "path" to "/api/adb/tcp/enable", "desc" to "Enable network ADB (needs Root)"),
            mapOf("method" to "POST", "path" to "/api/adb/tcp/disable", "desc" to "Disable network ADB (needs Root)"),
            mapOf("method" to "POST", "path" to "/api/input/tap", "desc" to "{x,y} tap (needs Root)"),
            mapOf("method" to "POST", "path" to "/api/input/swipe", "desc" to "{x1,y1,x2,y2,durationMs} swipe"),
            mapOf("method" to "POST", "path" to "/api/input/text", "desc" to "{text} type text"),
            mapOf("method" to "POST", "path" to "/api/input/keyevent", "desc" to "{code} keyevent"),
            mapOf("method" to "POST", "path" to "/api/ui/launch", "desc" to "{package,activity?} launch app"),
            mapOf("method" to "POST", "path" to "/api/ui/force-stop", "desc" to "{package} force-stop"),
            mapOf("method" to "GET", "path" to "/api/files/list", "desc" to "?path= &root=true list dir"),
            mapOf("method" to "POST", "path" to "/api/files/write", "desc" to "{path,content,root?} write file"),
            mapOf("method" to "GET", "path" to "/api/camera/frame", "desc" to "JPEG ?facing=back|front ($codeNote CAMERA)"),
            mapOf("method" to "GET", "path" to "/api/files/read", "desc" to "?path= relative under Termux home ($codeNote storage)"),
            mapOf("method" to "GET", "path" to "/api/contacts", "desc" to "Contacts ($codeNote READ_CONTACTS)"),
            mapOf("method" to "GET", "path" to "/api/sms/threads", "desc" to "SMS threads ($codeNote READ_SMS)"),
            mapOf("method" to "GET", "path" to "/api/sms/messages", "desc" to "?address= ($codeNote READ_SMS)"),
            mapOf("method" to "GET", "path" to "/api/phone/info", "desc" to "SIM/operator ($codeNote READ_PHONE_STATE)"),
            mapOf("method" to "GET", "path" to "/api/vnc/status", "desc" to "Editor VNC diagnostics (Xvfb/x11vnc/port/log)"),
            mapOf("method" to "POST", "path" to "/api/vnc/start", "desc" to "Start Xvfb + x11vnc (:99 port 15901)"),
            mapOf("method" to "POST", "path" to "/api/editor/open", "desc" to "JSON {path} open EditTextActivity"),
            mapOf(
                "method" to "GET",
                "path" to "/api/editor/lsp/status",
                "desc" to "Editor LSP/jdt-ls status + diagnostics summary"
            ),
            mapOf(
                "method" to "GET",
                "path" to "/api/editor/lsp/diagnostics",
                "desc" to "Current publishDiagnostics snapshot"
            ),
            mapOf(
                "method" to "GET",
                "path" to "/api/editor/lsp/stderr",
                "desc" to "jdt-ls stderr tail ?lines="
            ),
            mapOf(
                "method" to "POST",
                "path" to "/api/editor/lsp/definition",
                "desc" to "Probe go-to-definition {path?,line?,column?,word?,occurrence?}; editor must be open"
            ),
            mapOf("method" to "GET", "path" to "/api/llm/tools", "desc" to "List all LLM agent tool names"),
            mapOf("method" to "POST", "path" to "/api/llm/tool", "desc" to "Run LLM tool {tool, arguments}"),
            mapOf("method" to "POST", "path" to "/api/config/get", "desc" to "Get ZT config {group?, keys?}"),
            mapOf("method" to "POST", "path" to "/api/config/set", "desc" to "Set config {key,value} incl. font_color/back_color"),
            mapOf("method" to "POST", "path" to "/api/config/zt", "desc" to "Run zt command {command}"),
            mapOf("method" to "GET", "path" to "/api/beautify/colors", "desc" to "Get font & overlay colors"),
            mapOf("method" to "POST", "path" to "/api/beautify/colors", "desc" to "Set colors {font_color,back_color}"),
            mapOf("method" to "POST", "path" to "/api/beautify/clear", "desc" to "Clear beautify (menu Clear Style)"),
            mapOf("method" to "GET", "path" to "/api/containers", "desc" to "List Termux multi-containers"),
            mapOf("method" to "POST", "path" to "/api/containers/switch", "desc" to "Switch container {container_id,restart_app?}"),
            mapOf("method" to "POST", "path" to "/api/containers/delete", "desc" to "Delete container {container_id,user_confirmed}"),
        )
    }

    private fun curlRows(base: String, code: String): List<Map<String, String>> {
        val q = "?code=$code"
        return listOf(
            mapOf(
                "name" to "Discovery",
                "cmd" to "curl -s \"$base/$q\""
            ),
            mapOf(
                "name" to "Permissions",
                "cmd" to "curl -s \"$base/api/permissions$q\""
            ),
            mapOf(
                "name" to "Terminal snapshot",
                "cmd" to "curl -s \"$base/api/terminal/snapshot$q&maxChars=12000\""
            ),
            mapOf(
                "name" to "Exec command",
                "cmd" to "curl -s -X POST \"$base/api/terminal/exec$q\" -H \"Content-Type: application/json\" -d '{\"command\":\"pwd && ls -la\",\"waitMs\":3000}'"
            ),
            mapOf(
                "name" to "logcat",
                "cmd" to "curl -s \"$base/api/logs/logcat$q&lines=300&filter=EditorVncPanel\""
            ),
            mapOf(
                "name" to "Crash history",
                "cmd" to "curl -s \"$base/api/crashes$q\""
            ),
            mapOf(
                "name" to "Crash detail",
                "cmd" to "curl -s \"$base/api/crashes/detail$q&id=CRASH_ID\""
            ),
            mapOf(
                "name" to "Timer status",
                "cmd" to "curl -s \"$base/api/timer/status$q\""
            ),
            mapOf(
                "name" to "Root status",
                "cmd" to "curl -s \"$base/api/root/status$q\""
            ),
            mapOf(
                "name" to "Root exec",
                "cmd" to "curl -s -X POST \"$base/api/root/exec$q\" -H \"Content-Type: application/json\" -d '{\"command\":\"id && getprop ro.build.version.release\",\"timeoutMs\":5000}'"
            ),
            mapOf(
                "name" to "Root screenshot",
                "cmd" to "curl -s \"$base/api/screenshot$q&source=root\" -o screen.png"
            ),
            mapOf(
                "name" to "UI tap",
                "cmd" to "curl -s -X POST \"$base/api/input/tap$q\" -H \"Content-Type: application/json\" -d '{\"x\":540,\"y\":1200}'"
            ),
            mapOf(
                "name" to "Enable network ADB",
                "cmd" to "curl -s -X POST \"$base/api/adb/tcp/enable$q\" -H \"Content-Type: application/json\" -d '{\"port\":5555}'"
            ),
            mapOf(
                "name" to "System status",
                "cmd" to "curl -s \"$base/api/system/status$q\""
            ),
            mapOf(
                "name" to "Screenshot",
                "cmd" to "curl -s \"$base/api/screenshot$q&source=auto\" -o screen.png"
            ),
            mapOf(
                "name" to "Read file",
                "cmd" to "curl -s \"$base/api/files/read$q&path=.zerotermux/x11vnc.log\""
            ),
            mapOf(
                "name" to "VNC status",
                "cmd" to "curl -s \"$base/api/vnc/status$q\""
            ),
            mapOf(
                "name" to "Start VNC",
                "cmd" to "curl -s -X POST \"$base/api/vnc/start$q\""
            ),
            mapOf(
                "name" to "Open editor",
                "cmd" to "curl -s -X POST \"$base/api/editor/open$q\" -H \"Content-Type: application/json\" -d '{\"path\":\"project/project_java/Hello.java\"}'"
            ),
            mapOf(
                "name" to "VNC black screen",
                "cmd" to "curl -s -X POST \"$base/api/terminal/exec$q\" -H \"Content-Type: application/json\" -d '{\"command\":\"export DISPLAY=:99; pgrep -af x11vnc\",\"waitMs\":4000}'"
            ),
            mapOf(
                "name" to "Beautify colors",
                "cmd" to "curl -s -X POST \"$base/api/beautify/colors$q\" -H \"Content-Type: application/json\" -d '{\"font_color\":\"#00FF00\",\"back_color\":\"#000000\"}'"
            ),
            mapOf(
                "name" to "LLM set config",
                "cmd" to "curl -s -X POST \"$base/api/llm/tool$q\" -H \"Content-Type: application/json\" -d '{\"tool\":\"set_zerotermux_config\",\"arguments\":{\"key\":\"font_color\",\"value\":\"#FF0000\"}}'"
            ),
            mapOf(
                "name" to "Get beautify colors",
                "cmd" to "curl -s \"$base/api/beautify/colors$q\""
            ),
            mapOf(
                "name" to "Clear beautify",
                "cmd" to "curl -s -X POST \"$base/api/beautify/clear$q\""
            ),
            mapOf(
                "name" to "LLM reset beautify",
                "cmd" to "curl -s -X POST \"$base/api/llm/tool$q\" -H \"Content-Type: application/json\" -d '{\"tool\":\"reset_zerotermux_beautify\",\"arguments\":{}}'"
            ),
            mapOf(
                "name" to "List containers",
                "cmd" to "curl -s \"$base/api/containers$q\""
            ),
            mapOf(
                "name" to "Switch container",
                "cmd" to "curl -s -X POST \"$base/api/containers/switch$q\" -H \"Content-Type: application/json\" -d '{\"container_id\":\"files1\",\"restart_app\":\"true\"}'"
            )
        )
    }

    private fun errorRows(): List<Map<String, String>> {
        return listOf(
            mapOf("signal" to "locked: true", "meaning" to "No match code", "action" to "Ask user for 7-digit code"),
            mapOf("signal" to "invalid or missing match_code", "meaning" to "Wrong or missing code", "action" to "Ask user to re-read code in Settings"),
            mapOf("signal" to "permission_required / hint_for_user_en", "meaning" to "Permission denied", "action" to "Relay hint_for_user_en and ask user to grant in Settings"),
            mapOf("signal" to "screenshot failed", "meaning" to "Screenshot failed", "action" to "Try ?source=root or ask user to bring ZeroTermux to the foreground"),
            mapOf("signal" to "root_mode_disabled", "meaning" to "Root mode off", "action" to "Ask user to enable Root full debug in Settings"),
            mapOf("signal" to "root_unavailable", "meaning" to "su unavailable", "action" to "Ask user to grant ZeroTermux root in Magisk/SU"),
            mapOf("signal" to "service disabled", "meaning" to "Feature disabled", "action" to "Ask user to re-enable External AI debug")
        )
    }

    fun localeToMap(doc: DocLocale): Map<String, Any?> = mapOf(
        "title" to doc.title,
        "subtitle" to doc.subtitle,
        "overview" to doc.overview,
        "security" to mapOf(
            "title" to doc.securityTitle,
            "bullets" to doc.securityBullets
        ),
        "user_setup" to mapOf(
            "title" to doc.userSetupTitle,
            "steps" to doc.userSetupSteps
        ),
        "auth" to mapOf(
            "title" to doc.authTitle,
            "methods" to doc.authMethods,
            "query_param" to ZtAiDebugMatchCodeHelper.QUERY_PARAM,
            "header" to ZtAiDebugMatchCodeHelper.HEADER_NAME,
            "format" to "7-digit number"
        ),
        "workflow" to mapOf(
            "title" to doc.workflowTitle,
            "steps" to doc.workflowSteps
        ),
        "endpoints" to mapOf(
            "title" to doc.endpointsTitle,
            "items" to doc.endpoints
        ),
        "curl_examples" to mapOf(
            "title" to doc.curlTitle,
            "items" to doc.curlExamples
        ),
        "errors" to mapOf(
            "title" to doc.errorsTitle,
            "items" to doc.errors
        ),
        "workstation_note" to doc.workstationNote,
        "for_ai" to doc.forAiSummary
    )

    fun buildI18nDocs(port: Int, sampleIp: String, codePlaceholder: String): Map<String, Any?> {
        return mapOf(
            "docs_version" to DOCS_VERSION,
            "languages" to LANGUAGES,
            "default_language" to "en",
            "html_url_hint" to "Append ?format=html for human-readable page",
            "i18n" to mapOf("en" to localeToMap(docLocale(port, sampleIp, codePlaceholder)))
        )
    }

    fun buildForAiBlock(authorized: Boolean, port: Int, sampleIp: String, code: String?): Map<String, Any?> {
        val codePh = code ?: "XXXXXXX"
        val base = "http://$sampleIp:$port"
        return mapOf(
            "role" to "external_debug_agent",
            "read_this_first" to true,
            "authorized" to authorized,
            "instruction" to if (authorized) {
                "Match code accepted. Read docs.i18n.en. Follow workflow.steps. Append ?code=$codePh to every URL."
            } else {
                "Service reachable but locked. Read docs.i18n for full API spec. Ask user for 7-digit match code from ZeroTermux Settings → External AI debug → eye icon. Then GET $base/?code=CODE"
            },
            "recommended_first_requests" to if (authorized && code != null) {
                listOf(
                    "GET $base/?code=$code",
                    "GET $base/api/root/status?code=$code",
                    "GET $base/api/permissions?code=$code",
                    "GET $base/api/system/status?code=$code",
                    "GET $base/api/terminal/snapshot?code=$code"
                )
            } else {
                listOf(
                    "GET $base/  (locked overview, no code)",
                    "GET $base/?code=USER_CODE  (full docs after user provides code)"
                )
            },
            "response_fields_for_ai" to listOf(
                "hint_for_ai — follow this when present",
                "hint_for_user_en — relay to user verbatim",
                "docs.i18n.en.for_ai — role summary"
            ),
            "root_debug_sequence" to listOf(
                "GET $base/api/root/status?code=$codePh",
                "GET $base/api/screenshot?code=$codePh&source=root",
                "POST $base/api/root/exec?code=$codePh {\"command\":\"dumpsys activity top\",\"timeoutMs\":8000}",
                "POST $base/api/input/tap?code=$codePh {\"x\":540,\"y\":1200}",
                "POST $base/api/adb/tcp/enable?code=$codePh {\"port\":5555}"
            ),
            "vnc_debug_sequence" to listOf(
                "POST $base/api/terminal/exec?code=$codePh {\"command\":\"export DISPLAY=:99; pgrep -af x11vnc\",\"waitMs\":4000}",
                "GET $base/api/files/read?code=$codePh&path=.zerotermux/x11vnc.log",
                "GET $base/api/screenshot?code=$codePh",
                "GET $base/api/logs/logcat?code=$codePh&lines=200&filter=EditorVncPanel"
            )
        )
    }

    fun buildHtml(
        port: Int,
        ips: List<String>,
        authorized: Boolean,
        code: String?
    ): String {
        val sampleIp = ips.firstOrNull() ?: "<phone-ip>"
        val codePh = if (authorized && code != null) code else "XXXXXXX"
        val lockedBanner = if (authorized) "" else """
            <div class="banner locked">
              <strong>🔒 Locked</strong> —
              Provide ?code=7-digit-match-code for full access. Below is public documentation.
            </div>
        """.trimIndent()

        val docSection = renderHtmlSection(docLocale(port, sampleIp, codePh))

        val ipList = if (ips.isEmpty()) "<li>$sampleIp</li>" else ips.joinToString("") { "<li><code>$it</code></li>" }
        val jsonLink = if (authorized && code != null) {
            "/?code=$code"
        } else {
            "/"
        }

        return """
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="utf-8"/>
  <meta name="viewport" content="width=device-width, initial-scale=1"/>
  <title>ZeroTermux AI Debug API :$port</title>
  <style>
    * { box-sizing: border-box; }
    body { font-family: system-ui, -apple-system, sans-serif; margin: 0; padding: 16px;
           background: #1a1a1a; color: #e8e8e8; line-height: 1.55; max-width: 920px; margin-inline: auto; }
    h1 { font-size: 1.35rem; margin: 0 0 4px; color: #fff; }
    h2 { font-size: 1.05rem; margin: 1.4em 0 0.5em; color: #7ec8ff; border-bottom: 1px solid #333; padding-bottom: 4px; }
    h3 { font-size: 0.95rem; margin: 1em 0 0.4em; color: #ccc; }
    .sub { color: #999; font-size: 0.9rem; margin-bottom: 12px; }
    .banner { padding: 10px 12px; border-radius: 6px; margin: 12px 0; }
    .banner.locked { background: #4a3000; border: 1px solid #886600; color: #ffe0a0; }
    .banner.ok { background: #0a3d2a; border: 1px solid #1a6b4a; color: #a0ffc0; }
    ul, ol { padding-left: 1.3em; }
    li { margin: 0.25em 0; }
    code, pre { font-family: ui-monospace, monospace; font-size: 0.85rem; }
    pre { background: #111; border: 1px solid #333; border-radius: 6px; padding: 10px; overflow-x: auto; white-space: pre-wrap; word-break: break-all; }
    table { width: 100%; border-collapse: collapse; font-size: 0.88rem; margin: 8px 0; }
    th, td { border: 1px solid #333; padding: 6px 8px; text-align: left; vertical-align: top; }
    th { background: #252525; color: #aaa; }
    .lang-block { margin-top: 28px; padding-top: 8px; border-top: 2px solid #444; }
    .nav { font-size: 0.85rem; margin-bottom: 16px; }
    .nav a { color: #7ec8ff; margin-right: 12px; }
    .warn li { color: #ffb080; }
  </style>
</head>
<body>
  <div class="nav">
    <a href="$jsonLink">JSON</a>
    <a href="/?format=html">HTML</a>
  </div>
  ${if (authorized) "<div class=\"banner ok\">✓ Authorized · code=<code>$codePh</code></div>" else lockedBanner}
  <p class="sub">LAN IPs: <ul style="display:inline; list-style:none; padding:0;">$ipList</ul> · Port <code>$port</code> · ZT Workstation <code>19999</code> (separate)</p>
  $docSection
  <h2>Machine-readable</h2>
  <p>AI agents: <code>GET $jsonLink</code> returns JSON with <code>docs.i18n.en</code> and <code>for_ai</code> block.</p>
</body>
</html>
        """.trimIndent()
    }

    private fun renderHtmlSection(doc: DocLocale): String {
        val bullets = doc.securityBullets.joinToString("") { "<li>$it</li>" }
        val setup = doc.userSetupSteps.mapIndexed { i, s -> "<li>$s</li>" }.joinToString("")
        val auth = doc.authMethods.joinToString("") { "<li><code>${escapeHtml(it)}</code></li>" }
        val workflow = doc.workflowSteps.joinToString("") { "<li><code>${escapeHtml(it)}</code></li>" }
        val endpointRows = doc.endpoints.joinToString("") { e ->
            "<tr><td>${e["method"]}</td><td><code>${escapeHtml(e["path"] ?: "")}</code></td><td>${escapeHtml(e["desc"] ?: "")}</td></tr>"
        }
        val curls = doc.curlExamples.joinToString("") { ex ->
            "<h3>${escapeHtml(ex["name"] ?: "")}</h3><pre>${escapeHtml(ex["cmd"] ?: "")}</pre>"
        }
        val errors = doc.errors.joinToString("") { e ->
            "<tr><td><code>${escapeHtml(e["signal"] ?: "")}</code></td><td>${escapeHtml(e["meaning"] ?: "")}</td><td>${escapeHtml(e["action"] ?: "")}</td></tr>"
        }
        return """
  <section class="lang-block">
    <h1>${escapeHtml(doc.title)}</h1>
    <p class="sub">${escapeHtml(doc.subtitle)}</p>
    <p>${escapeHtml(doc.overview)}</p>
    <h2>${escapeHtml(doc.securityTitle)}</h2>
    <ul class="warn">$bullets</ul>
    <h2>${escapeHtml(doc.userSetupTitle)}</h2>
    <ol>$setup</ol>
    <h2>${escapeHtml(doc.authTitle)}</h2>
    <ul>$auth</ul>
    <h2>${escapeHtml(doc.workflowTitle)}</h2>
    <ol>$workflow</ol>
    <h2>${escapeHtml(doc.endpointsTitle)}</h2>
    <table><tr><th>Method</th><th>Path</th><th>Description</th></tr>$endpointRows</table>
    <h2>${escapeHtml(doc.curlTitle)}</h2>
    $curls
    <h2>${escapeHtml(doc.errorsTitle)}</h2>
    <table><tr><th>Signal</th><th>Meaning</th><th>AI action</th></tr>$errors</table>
    <p><em>${escapeHtml(doc.workstationNote)}</em></p>
    <h2>for_ai</h2>
    <pre>${escapeHtml(doc.forAiSummary)}</pre>
  </section>
        """.trimIndent()
    }

    private fun escapeHtml(s: String): String {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
    }
}
