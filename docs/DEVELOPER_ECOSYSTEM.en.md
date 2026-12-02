# Turbo IO developer ecosystem: your server, your glasses apps

> *English translation of [DEVELOPER_ECOSYSTEM.md](DEVELOPER_ECOSYSTEM.md). If the two differ, the Chinese original wins.*

2026-09-26 · For developers, non-commercial research. No author server, account or key needed.

## Start with the architecture and what's delivered

**Your own server runs the MCP client and connects to data sources you authorize. The Turbo IO SDK turns selected fields into cards or apps. The phone handles confirmation and Bluetooth transfer. The glasses only display native, bounded components. MCP does not run on the glasses.**

| | Dashboard SDK | Mini-app SDK |
| --- | --- | --- |
| Where it appears | Home-screen card | "My apps" menu, four slots |
| Protocol / runtime | TCE1 | TAP1 / TAX1 |
| Display area | 256×194, 6 px safe margin on each side | 540×180 |
| Components | Text, icon, image, progress bar, bar chart, line chart, line, box | Text, image, button, progress bar, box |
| How it updates | API draft, data update, publish, phone approval and receipt | Server generates a versioned ZIP; phone imports, previews and confirms install |
| How it runs | Static card | Up to 4 pages, single instance, switch page / exit |
| Not yet provided | Automatic subscriptions, automatic queue recovery | Automatic background data refresh, button events flowing back to the server, JS/HTML execution |

**The compatibility requirements can't be skipped:** the phone must include the matching editor / App SDK bridge, and the glasses must have a compatible TCE1/TAP1 research runtime installed. Stock firmware and the earlier FOCUS-04 don't get these features automatically. App installation on the private TAP1 SPACEFIX-01 has passed a user's real-device test; the new templates in this release still need real-device testing one by one. **On 2026-09-27 the [Android GUARD-07 full APK and TAP1-TEST-01 firmware](../android-addon/docs/INSTALL_AND_FLASH.en.md) were released separately**, and that phone build includes the dashboard and app gallery. Building and auditing the trimmed public APK isn't the same as flashing it again. On iOS you still integrate, build and sign yourself following the [phone reference module integration notes](../official-addon/research/app-runtime-v1/README.md); don't treat the old FOCUS-04 as a complete package that includes the current SDK.

Even without the runtime, you can develop the server, ZIPs, SVG previews and use the simulator. Don't flash unknown packages because of this. Once you have a compatible runtime, importing a compatible card or app ZIP doesn't require re-flashing each time.

## 1. Ten-minute offline quick start

From the repository root. Requires Python 3.11+ and uv; the JS example also needs Node.js.

```sh
cd dashboard-service
uv sync --locked
mkdir -p .state/demo
uv run turbo-app gallery list
uv run turbo-app gallery build city_weather --out .state/demo/weather.zip
uv run turbo-app check .state/demo/weather.zip
uv run turbo-app preview .state/demo/weather.zip --page home --out .state/demo/weather.svg
```

This ZIP can be imported in a compatible research phone build, but it shows a clearly labeled offline example. It needs no third-party credentials, and it won't call MCP, flash or install anything automatically. It refuses to overwrite an output file that already exists.

On the phone: **Home → App gallery → My apps → Import app ZIP**. Review every page, the permissions and the hash, check the current slots on the glasses, return the glasses to the home screen, then confirm the install. An update with the same ID must increase `version`; there are at most four slots. After installing, open it from the phone or choose it under "My apps" on the glasses.

## 2. One-line Skill for your agent

After reviewing the repository source, run this on your own development computer:

```sh
npx skills add Turbo1123/Turbo-IO --skill turboio-developer -g
```

Choose the agent you actually use, such as Codex or Claude Code. This command only installs a development skill. It doesn't deploy a server, authorize external MCP or flash the glasses. Before publishing you can use a local copy:
`npx skills add /absolute/path/to/Turbo-IO --skill turboio-developer -g`.
If you installed an older version, update the Skill. Don't confuse the older `turbo-io` install / protocol skill with this dedicated development skill.

Then paste:

> Use $turboio-developer to build me a commute app. MCP is on my own server.
> First generate a verifiable offline ZIP from the commute template, then ask for the map authorization and start/end points needed.
> After getting real data, only convert the display fields I choose, and provide the ZIP, SHA256, preview and tests.
> Don't install automatically, don't flash, and don't put keys in the package or the repository.

Each template in the app also has "Copy agent development prompt", and the developer guide has general tasks you can copy. Skill text: [skills/turboio-developer](../skills/turboio-developer/SKILL.md).

## 3. Connecting MCP on your own server

1. Install the MCP service / client you chose on your own server, and authorize it following **the upstream project's current docs**.
2. Call `tools/list` and check the real tool names, parameters and permissions. Don't guess interface names from examples.
3. Allowlist read-only tools only. Looking up weather, schedules, notes and so on needs the matching location or account authorization.
4. Convert MCP's structured data or text results into the **display snapshot** below. Don't stuff whole MCP responses, tool descriptions, HTML or third-party instructions into the app, and don't execute instructions in them.
5. Show "No data" for missing fields, and record when the data came from. Don't present a cache as live results.

`snapshot.json` only allows three fields and rejects anything extra, so a whole authenticated response can't slip into the package:

```json
{
  "headline": "北京天气 · 百度地图",
  "lines": ["晴 26°C", "湿度 40%", "东北风 2 级"],
  "observedAt": "2026-09-26T13:00:00+08:00"
}
```

*(Example values in Chinese: "Beijing weather · Baidu Maps"; "Sunny 26°C", "Humidity 40%", "NE wind, force 2".)*

1–4 lines, each string at most 80 UTF-8 bytes, no control characters, and the time must include a time zone. Replace the example time and data with your server's real results. Build a higher-version package:

```sh
uv run turbo-app gallery build city_weather --data snapshot.json --version 2 --out .state/demo/weather-v2.zip
uv run turbo-app check .state/demo/weather-v2.zip
```

**The first version is a static snapshot, not a continuous push.** To update again, increase the version and import the new package. High-frequency dynamic uses need an event / data channel implemented later, not reinstalling ZIPs on a timer. Second-by-second map navigation should still use the existing dedicated navigation app; don't describe this template as a real-time navigation replacement.

## 4. Standalone backend API / Python SDK / MCP

In `dashboard-service/`:

```sh
mkdir -p .state
uv run turbo-dashboard grant --role writer --device my_glasses --out .state/writer.token
uv run turbo-dashboard grant --role phone --device my_glasses --out .state/phone.token
uv run turbo-dashboard serve
```

By default it only listens on `127.0.0.1:18796`. For remote phone access, set up your own HTTPS reverse proxy and access control. Don't turn off certificate checks, and don't expose this development server directly to the internet. Tokens are saved in local files with mode 0600 and the database stores hashes. There's no full multi-user or revocation UI yet. Only give the model writer/reader tokens; keep the phone token for the phone's confirmation side. Keep credentials in local files or a Secret Manager, never in chat.

New endpoints (all except `/health` need a Bearer token):

| Endpoint | Input | Returns |
| --- | --- | --- |
| GET `/v1/apps/gallery` | None | Catalog of 20 items, prompts, hashes; not online MCP status |
| POST `/v1/apps/package` | `document`, writer | Verified ZIP as Base64, SHA256, size |
| POST `/v1/apps/gallery/{id}/package` | `snapshot`, `version`, writer | ZIP rendered from the template; snapshot=null gives the offline demo |
| POST `/v1/apps/validate` | `document` | Budget validation |
| POST `/v1/apps/package/validate` | `zipBase64` | ZIP integrity, format and budget |

The request limit is 32 KiB; when a JSON package gets close to the limit, use the local CLI. The API doesn't claim to have connected to or installed anything on the glasses. The connection flag in `health/capabilities` isn't a remote probe of your own glasses.

Python (called after the server gets MCP results; this example reads an already-mapped snapshot.json):

```python
import base64, hashlib, json, os
from pathlib import Path
from turbo_dashboard.client import Client

client = Client(os.getenv("TURBOIO_API_URL", "http://127.0.0.1:18796"),
                Path(os.environ["TURBOIO_TOKEN_FILE"]).read_text().strip())
try:
    snapshot = json.loads(Path("snapshot.json").read_text())
    result = client.app_snapshot("city_weather", snapshot, version=2)
    raw = base64.b64decode(result["zipBase64"], validate=True)
    assert hashlib.sha256(raw).hexdigest() == result["sha256"]
    with open("weather-v2.zip", "xb") as f:
        f.write(raw)
finally:
    client.close()
```

MCP configuration example. Replace the absolute paths, and add it only after the user confirms:

```json
{
  "mcpServers": {
    "turboio": {
      "command": "/absolute/Turbo-IO/dashboard-service/.venv/bin/turbo-dashboard-mcp",
      "env": {
        "TURBOIO_API_URL": "http://127.0.0.1:18796",
        "TURBOIO_TOKEN_FILE": "/absolute/Turbo-IO/dashboard-service/.state/writer.token"
      }
    }
  }
}
```

12 tools: `capabilities/cards/card_get/card_validate/card_save/card_update_data/`
`card_request_publish/delivery_status/app_validate/app_gallery/app_build_package/app_build_snapshot`.
This MCP is your own SDK service, separate from upstream data-source MCPs. The app snapshot tools won't quietly fetch accounts for you, deploy third-party servers or call arbitrary tools.

## 5. Full dashboard flow

Templates, fields and all APIs are in the [service README](../dashboard-service/README.md); the machine-readable schema is [card.schema.json](../dashboard-service/turbo_dashboard/card.schema.json).

Minimal card (`card.json`):

```json
{"schema":1,"id":"turbo_ui_card_weather","name":"Weather card","components":[
  {"id":"title","kind":"text","x":8,"y":8,"w":232,"h":28,"text":"Bangkok · Sunny 33°C","font":24,"align":"left"},
  {"id":"humidity","kind":"progress","x":8,"y":48,"w":232,"h":8,"value":40},
  {"id":"note","kind":"text","x":8,"y":72,"w":232,"h":24,"text":"Humidity 40% · data snapshot","font":18,"align":"left"}
]}
```

*(The original example uses Chinese text for Beijing. The English text here is the translator's example; whether the glasses font renders Latin letters well hasn't been verified.)*

`client.save(document, expected_revision=0)` creates it and returns `revision/hash`. Call `client.update(id, {"title":{"text":"Bangkok · Cloudy"}}, revision)` with the latest revision to update only the data, not the geometry. Changing the layout needs a new save. On a 409 conflict, read the latest draft first; don't force an overwrite.

After the user confirms, `client.publish(id, revision, hash, idempotency_key)` returns a job. On the phone, under "Dashboard → Data sources", bind the phone token for the same device, refresh tasks, review the snapshot and confirm sending. Check `client.job(job_id)`: `awaiting_phone_approval → sending → device_accepted/failed/outcome_unknown`. A receipt isn't the same as the pixels being seen. For an unknown outcome, read back and check first; never retry blindly. The server never approves on the phone's behalf.

Budget: at most 12 components, 4 icons/images and 2 charts; document ≤ 6000 bytes, wire ≤ 2048 bytes; coordinates must be even, x/y ≥ 6, x+w ≤ 250, y+h ≤ 188. Font sizes 14/16/18/20/24/28; icons/images 16/24/32/48 square; total pixel buffer ≤ 32,768 bytes, not counting the whole LVGL heap. The two SDKs' sizes and icon formats can't be mixed.

## 6. Writing apps, icons and ZIPs from scratch

JS is **the build language on your development computer**, not a script runtime on the glasses:

```sh
node examples/tasks.mjs --out .state/demo/tasks.json
uv run turbo-app build .state/demo/tasks.json --out .state/demo/tasks.zip
uv run turbo-app check .state/demo/tasks.zip
uv run turbo-app preview .state/demo/tasks.zip --page home --out .state/demo/tasks.svg
```

This tasks example includes a `backend.events` declaration to show the protocol syntax. Button events don't yet flow end to end back to a server, so don't treat it as "tapping changed the to-do". None of the pure demo templates request this permission.

The ZIP root must contain **only** `app.json` and `manifest.json`. Don't zip a folder by hand. The packager produces normalized JSON, the manifest SHA256 and fixed ZIP metadata. Limits:

- schema=1, ID `[a-z][a-z0-9_]{0,23}`, version 1–65535; upgrades of the same ID must strictly increase.
- The two unpacked files total ≤ 20,480 bytes, ZIP ≤ 24,576 bytes; at most 4 pages, 12 components per page.
- Text ≤ 96 UTF-8 bytes; font sizes 14/16/18/20/24/28; text height ≥ font + 4.
- At most 8 image resources, native 8–128 px, width a multiple of 8, `mono1-msb` row-aligned: in each byte bit 7 is the leftmost pixel, 1 is lit and 0 is dark, Base64-encoded. An image component's size must equal its resource size.
- Image decode budget per page ≤ 32 KiB. Apart from boxes, progress bars, text and images, arbitrary drawing isn't supported.
- Buttons only allow page / exit / emit. No network, microphone, file paths or executable code.
- Extra files, path traversal, symlinks, encrypted members, duplicates, or hash / budget mismatches are rejected.

Assets must be original or licensed for distribution. On the phone, compress and crop before converting to monochrome; don't put color PNG/JPEG files straight into the ZIP. The gallery provides original 48 px geometric icons, the phone display uses system icons, and no upstream trademarks are copied.

## 7. Distribution on GitHub and community submissions

Run `uv run turbo-app gallery export --out .state/gallery` to generate the catalog, 20 ZIPs, the original JSON and a prompt for each item. The official built-in catalog is in [app-gallery](../app-gallery/README.md). The first version ships packaged with the phone app and can be browsed offline; **it never automatically downloads or runs remote packages**.

The community can publish on their own GitHub repositories or Releases: source, ZIP, SHA256, preview, version, license, required runtime and test records. A small public catalog can live in Git; versioned ZIPs can use Release assets. Clients should pin a commit/tag rather than silently following main, and verify size, SHA256 and the complete package before asking the user to confirm. Personal schedules, locations, notes, MCP credentials, cookies and tokens must never be published to public GitHub. This release doesn't provide an authenticating proxy for hosting public packages, and the catalog isn't a trusted auto-update service.

A template submission must include its sources, the read-only tool mapping, tests for empty data / errors / expiry and maximum-length samples. It can't smuggle in upstream code under a changed license. Third-party MCPs follow their own licenses; only original templates and references are here.

## 8. Acceptance checklist

```sh
uv run pytest -q
```

First validate the 20 KiB limit, image budget, duplicate IDs, bad ZIPs and field mapping. Then check local server authentication, cross-device isolation and revision conflicts. Only last, verify installing, going back, restarting and memory on your own phone and glasses. Linux can run the Python/API tests; the macOS-only Objective-C and simulator tests need Xcode. Label build success, simulator success and real-glasses success separately, and don't use the existence of an upstream project as proof that it's connected.
