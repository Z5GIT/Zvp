#!/usr/bin/env python3
"""Apply the ZoomJo v1.0 branding/UI overlay to a pinned Aether source checkout."""
from __future__ import annotations

import re
import shutil
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
OVERLAY = ROOT / "overlay"

EN = {
    "zoomjo_home": "Home",
    "zoomjo_servers": "Servers",
    "zoomjo_settings": "Settings",
    "zoomjo_connected": "Connected",
    "zoomjo_connecting": "Connecting",
    "zoomjo_error": "Connection problem",
    "zoomjo_not_connected": "Not connected",
    "zoomjo_connected_description": "The connection has passed the traffic verification check.",
    "zoomjo_connecting_description": "Preparing and verifying the selected connection.",
    "zoomjo_idle_description": "Choose a connection method, then connect.",
    "zoomjo_disconnect": "Disconnect",
    "zoomjo_connect": "Connect",
    "zoomjo_cancel": "Cancel",
    "zoomjo_active_method": "CONNECTION MODE",
    "zoomjo_protocol": "Transport preference",
    "zoomjo_exit_region": "Preferred exit",
    "zoomjo_automatic": "Automatic",
    "zoomjo_profiles": "Connection profiles",
    "zoomjo_profiles_caption": "Saved settings for quick switching",
    "zoomjo_modes_caption": "Choose an available connection method. Only methods supported by the bundled core are shown.",
    "zoomjo_selected": "Selected",
    "zoomjo_connection_method": "Connection method",
    "zoomjo_disconnect_to_change": "Disconnect before changing the connection method.",
    "zoomjo_custom_configs": "Custom configurations",
    "zoomjo_custom_configs_caption": "Import files, links and subscription URLs",
    "zoomjo_advanced_connection": "Connection settings",
    "zoomjo_advanced_connection_caption": "Protocol, routing and connection behaviour",
    "zoomjo_protocol_auto": "Automatic",
    "zoomjo_mode_aether": "Aether / WARP",
    "zoomjo_mode_aether_psiphon": "Aether + Psiphon",
    "zoomjo_mode_tor": "Tor",
    "zoomjo_mode_aether_tor": "Aether + Tor",
    "zoomjo_mode_tor_psiphon": "Tor + Psiphon",
    "zoomjo_mode_tor_aether": "Tor + Aether",
    "zoomjo_mode_lantern": "Lantern (experimental in upstream core)",
    "zoomjo_mode_lantern_psiphon": "Lantern + Psiphon (experimental in upstream core)",
}

FA = {
    "zoomjo_home": "خانه",
    "zoomjo_servers": "سرورها",
    "zoomjo_settings": "تنظیمات",
    "zoomjo_connected": "متصل",
    "zoomjo_connecting": "در حال اتصال",
    "zoomjo_error": "مشکل در اتصال",
    "zoomjo_not_connected": "متصل نیست",
    "zoomjo_connected_description": "اتصال از مرحلهٔ بررسی عبور ترافیک عبور کرده است.",
    "zoomjo_connecting_description": "در حال آماده‌سازی و بررسی روش اتصال انتخاب‌شده.",
    "zoomjo_idle_description": "روش اتصال را انتخاب کنید و سپس متصل شوید.",
    "zoomjo_disconnect": "قطع اتصال",
    "zoomjo_connect": "اتصال",
    "zoomjo_cancel": "لغو اتصال",
    "zoomjo_active_method": "روش اتصال",
    "zoomjo_protocol": "انتقال تنظیم‌شده",
    "zoomjo_exit_region": "خروجی ترجیحی",
    "zoomjo_automatic": "خودکار",
    "zoomjo_profiles": "پروفایل‌های اتصال",
    "zoomjo_profiles_caption": "تنظیمات ذخیره‌شده برای جابه‌جایی سریع",
    "zoomjo_modes_caption": "یکی از روش‌های اتصال موجود را انتخاب کنید. فقط روش‌های پشتیبانی‌شده توسط هسته نمایش داده می‌شوند.",
    "zoomjo_selected": "انتخاب‌شده",
    "zoomjo_connection_method": "روش اتصال",
    "zoomjo_disconnect_to_change": "برای تغییر روش اتصال، ابتدا اتصال را قطع کنید.",
    "zoomjo_custom_configs": "کانفیگ‌های اختصاصی",
    "zoomjo_custom_configs_caption": "ورود فایل، لینک و آدرس اشتراک",
    "zoomjo_advanced_connection": "تنظیمات اتصال",
    "zoomjo_advanced_connection_caption": "پروتکل، مسیریابی و رفتار اتصال",
    "zoomjo_protocol_auto": "خودکار",
    "zoomjo_mode_aether": "Aether / WARP",
    "zoomjo_mode_aether_psiphon": "Aether + Psiphon",
    "zoomjo_mode_tor": "Tor",
    "zoomjo_mode_aether_tor": "Aether + Tor",
    "zoomjo_mode_tor_psiphon": "Tor + Psiphon",
    "zoomjo_mode_tor_aether": "Tor + Aether",
    "zoomjo_mode_lantern": "Lantern (آزمایشی در هستهٔ بالادست)",
    "zoomjo_mode_lantern_psiphon": "Lantern + Psiphon (آزمایشی در هستهٔ بالادست)",
}


def replace_once(path: Path, pattern: str, replacement: str, label: str) -> None:
    source = path.read_text(encoding="utf-8")
    updated, count = re.subn(pattern, replacement, source, count=1, flags=re.MULTILINE)
    if count != 1:
        raise SystemExit(f"Patch failed: expected exactly one match for {label} in {path}")
    path.write_text(updated, encoding="utf-8")


def put_string_resource(path: Path, name: str, value: str) -> None:
    escaped = (value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;"))
    pattern = rf'(<string\s+name="{re.escape(name)}"(?:\s+[^>]*)?>).*?(</string>)'
    data = path.read_text(encoding="utf-8")
    updated, count = re.subn(pattern, lambda m: m.group(1) + escaped + m.group(2), data, count=1, flags=re.DOTALL)
    if count:
        path.write_text(updated, encoding="utf-8")
        return
    if "</resources>" not in data:
        raise SystemExit(f"Invalid Android resources file: {path}")
    entry = f'    <string name="{name}">{escaped}</string>\n'
    path.write_text(data.replace("</resources>", entry + "</resources>", 1), encoding="utf-8")


def main() -> None:
    if len(sys.argv) != 2:
        raise SystemExit("Usage: patch_project.py /path/to/Aether-checkout")
    project = Path(sys.argv[1]).expanduser().resolve()
    if not (project / "app/build.gradle.kts").is_file():
        raise SystemExit(f"Not an Aether Android checkout: {project}")

    for source in OVERLAY.rglob("*"):
        if source.is_file():
            relative = source.relative_to(OVERLAY)
            target = project / relative
            target.parent.mkdir(parents=True, exist_ok=True)
            shutil.copy2(source, target)

    gradle = project / "app/build.gradle.kts"
    replace_once(gradle, r'applicationId\s*=\s*"studio\.cluvex\.aether"',
                 'applicationId = "ir.zoomjo.vpn"', "applicationId")
    replace_once(gradle, r'versionCode\s*=\s*22\b', 'versionCode = 1', "versionCode")
    replace_once(gradle, r'versionName\s*=\s*"1\.9\.0"', 'versionName = "1.0.0"', "versionName")

    (project / "PATCHLEVEL").write_text("1.0.0-zoomjo.1\n", encoding="utf-8")

    en_file = project / "app/src/main/res/values/strings.xml"
    fa_file = project / "app/src/main/res/values-fa/strings.xml"
    for path in (en_file, fa_file):
        if not path.is_file():
            raise SystemExit(f"Expected Android strings file missing: {path}")
    for name, value in EN.items():
        put_string_resource(en_file, name, value)
    for name, value in FA.items():
        put_string_resource(fa_file, name, value)

    replacements_en = {
        "app_name": "ZoomJo VPN",
        "notif_channel_desc": "Shows the ZoomJo VPN connection status",
        "notif_title": "ZoomJo VPN",
        "qs_tile_label": "ZoomJo VPN",
        "widget_desc": "Connect or disconnect ZoomJo VPN",
        "onboarding_title_1": "Welcome to ZoomJo VPN",
        "crash_title": "ZoomJo VPN stopped unexpectedly",
        "tagline": "Private connection, clearly.",
        "about_port_title": "Original Android app & integration — QW-AI-Code",
        "about_port_note": "The Android source and original connection features are retained from QW-AI-Code's Aether app. ZoomJo adds this release's branding and redesigned interface; the engine authors are credited above.",
    }
    replacements_fa = {
        "app_name": "ZoomJo VPN",
        "notif_channel_desc": "وضعیت اتصال ZoomJo VPN را نشان می‌دهد",
        "notif_title": "ZoomJo VPN",
        "qs_tile_label": "ZoomJo VPN",
        "widget_desc": "اتصال یا قطع ZoomJo VPN",
        "onboarding_title_1": "به ZoomJo VPN خوش آمدید",
        "crash_title": "ZoomJo VPN متوقف شد",
        "tagline": "اتصال خصوصی، ساده و شفاف.",
        "about_port_title": "برنامه و یکپارچه‌سازی اندروید — QW-AI-Code",
        "about_port_note": "سورس اندروید و قابلیت‌های اتصال نسخهٔ اصلی از برنامهٔ Aether متعلق به QW-AI-Code حفظ شده‌اند. ZoomJo هویت بصری و رابط این نسخه را بازطراحی کرده است؛ سازندگان موتور در بخش بالا معرفی شده‌اند.",
    }
    for name, value in replacements_en.items():
        put_string_resource(en_file, name, value)
    for name, value in replacements_fa.items():
        put_string_resource(fa_file, name, value)

    # Never inherit Aether's release identity or its publicly exposed CI key.
    github_dir = project / ".github"
    github_dir.mkdir(exist_ok=True)
    (github_dir / "expected-signer.txt").write_text("", encoding="utf-8")
    ci_signer = github_dir / "expected-signer-ci.txt"
    if ci_signer.exists():
        ci_signer.unlink()

    ignore = project / ".gitignore"
    ignore_text = ignore.read_text(encoding="utf-8") if ignore.exists() else ""
    additions = ["keystore.properties", "zoomjo-release.keystore", "*.keystore"]
    for item in additions:
        if item not in ignore_text.splitlines():
            ignore_text += ("\n" if ignore_text and not ignore_text.endswith("\n") else "") + item + "\n"
    ignore.write_text(ignore_text, encoding="utf-8")

    print("ZoomJo v1.0 overlay applied.")
    print("Package: ir.zoomjo.vpn | Version: 1.0.0 | Upstream namespace retained for source compatibility.")
    print("Next: create a private release keystore, build all native engines, then run Gradle tests/build.")


if __name__ == "__main__":
    main()
