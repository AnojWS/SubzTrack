"""Writes KnownServices.kt from the list below and the Simple Icons package (CC0).

Usage: python tools/generate_known_services.py <unpacked simple-icons folder>
Get the package with: npm pack simple-icons

A name with a colour has no logo in Simple Icons, usually because the brand owner asked for
it to be left out. Those show a letter on the brand colour. Do not add their logos by hand.
"""
import json
import pathlib
import re
import sys

# name | Simple Icons slug or #colour | other names people type
SERVICES = {
    "ENTERTAINMENT": """
Netflix|netflix
Spotify|spotify|spotify premium
YouTube Premium|youtube|youtube
YouTube Music|youtubemusic
YouTube TV|youtubetv
Disney+|#113CCF|disney plus
Prime Video|#1399FF|amazon prime video
Amazon Prime|#1F6FB5|amazon
HBO Max|hbomax|max
Hulu|#1CE783
Apple TV+|appletv|apple tv
Apple Music|applemusic
Apple One|apple|apple
Paramount+|paramountplus|paramount plus
Peacock|#000000
Crunchyroll|crunchyroll
Twitch|twitch
Plex|plex
DAZN|dazn
ESPN+|#CC0000|espn
MUBI|mubi
Viaplay|#E5004C
Rakuten Viki|#0C9BFF|viki
Tidal|tidal
Deezer|deezer
SoundCloud|soundcloud
Pandora|pandora
Audible|audible
Kindle Unlimited|#FF9900|kindle
Scribd|#1E7B85
PlayStation Plus|playstation|playstation|ps plus
Xbox Game Pass|#107C10|xbox|game pass
Nintendo Switch Online|#E60012|nintendo
EA Play|ea|ea
Ubisoft+|ubisoft|ubisoft
Steam|steam
Epic Games|epicgames
GeForce NOW|nvidia|nvidia
Discord Nitro|discord|discord
Roblox Premium|roblox|roblox
Patreon|patreon
""",
    "SOFTWARE": """
Google One|google|google
Google Drive|googledrive
Google Gemini|googlegemini|gemini
Google Play Pass|googleplay|google play
YouTube Studio|youtubestudio
iCloud+|icloud|icloud
Microsoft 365|#D83B01|office 365|microsoft
OneDrive|#0078D4
Adobe Creative Cloud|#DA1F26|adobe
Photoshop|#001E36|adobe photoshop
ChatGPT|#0D0D0D|chatgpt plus|openai
Claude|claude|claude pro|anthropic
Perplexity|perplexity
GitHub|github
GitHub Copilot|githubcopilot|copilot
Midjourney|#1A1A2E
Dropbox|dropbox
Notion|notion
Evernote|evernote
Todoist|todoist
Trello|trello
Asana|asana
ClickUp|clickup
Slack|#4A154B
Zoom|zoom
Canva|#00C4CC
Figma|figma
Framer|framer
Grammarly|grammarly
Miro|miro
Airtable|airtable
1Password|1password
Bitwarden|bitwarden
LastPass|lastpass
Dashlane|dashlane
NordVPN|nordvpn
ExpressVPN|expressvpn
Surfshark|surfshark
Proton|proton|proton mail
Proton VPN|protonvpn
Mullvad VPN|mullvad
JetBrains|jetbrains
Vercel|vercel
Netlify|netlify
Cloudflare|cloudflare
DigitalOcean|digitalocean
AWS|#232F3E|amazon web services
Google Cloud|googlecloud
Hostinger|hostinger
GoDaddy|godaddy
Namecheap|namecheap
Squarespace|squarespace
Wix|wix
WordPress|wordpress
Shopify|shopify
Mailchimp|mailchimp
Setapp|setapp
""",
    "UTILITIES": """
Internet|#0090B4|broadband|wifi
Mobile plan|#0090B4|phone|mobile
Electricity|#B26A00|power
Water|#1A73E8
Gas|#B4531A
Rent|#595C5D
Insurance|#2E7D5B
Dialog|#C4161C|dialog axiata
SLT-Mobitel|#0057A8|slt|mobitel
Hutch|#F26522
Airtel|airtel
Jio|jio
Vodafone|vodafone
AT&T|atandt|att
Verizon|verizon
T-Mobile|#E20074
Orange|orange
O2|o2
Starlink|#101418
""",
    "MISC": """
Duolingo|duolingo|super duolingo
Coursera|coursera
Udemy|udemy
Skillshare|skillshare
LinkedIn Premium|#0A66C2|linkedin
X Premium|x|twitter|twitter blue
Telegram Premium|telegram|telegram
Snapchat+|snapchat|snapchat
Medium|medium
Substack|substack
The New York Times|newyorktimes|new york times|nyt
The Washington Post|thewashingtonpost|washington post
Strava|strava
Fitbit Premium|fitbit|fitbit
Peloton|peloton
Headspace|headspace
Calm|#3B7DD8
MyFitnessPal|#0066EE
Gym|#2C2F30|fitness
Tinder|tinder
Bumble|#FFC629
Uber One|uber|uber
Uber Eats|ubereats
DoorDash DashPass|doordash|doordash
Deliveroo Plus|deliveroo|deliveroo
Grab|grab
PayPal|paypal
Revolut|revolut
""",
}

# Restrictions a logo's own licence can add on top of CC0; skip these.
FREE = {None, "CC0-1.0", "MIT", "Apache-2.0", "CC-BY-4.0", "CC-BY-3.0", "BSD-3-Clause", "ISC"}


def main(folder):
    package = pathlib.Path(folder)
    data = json.loads((package / "data/simple-icons.json").read_text("utf-8"))
    version = json.loads((package / "package.json").read_text("utf-8"))["version"]
    icons = {i.get("slug") or slug(i["title"]): i for i in data}
    out, size, logos, problems = [], 0, 0, []
    for category, block in SERVICES.items():
        for line in block.strip().splitlines():
            name, source, *aliases = line.split("|")
            path, color = None, source.lstrip("#")
            if not source.startswith("#"):
                icon = icons.get(source)
                file = package / f"icons/{source}.svg"
                if icon is None or not file.exists():
                    problems.append(f"{name}: no icon called {source}")
                    continue
                licence = (icon.get("license") or {}).get("type")
                if licence is not None:
                    problems.append(f"{name}: licence {licence}")
                if licence not in FREE:
                    problems.append(f"{name}: SKIPPED")
                    continue
                path = re.search(r' d="([^"]+)"', file.read_text("utf-8")).group(1)
                color = icon["hex"]
                size += len(path)
                logos += 1
            parts = [f'"{name}"', f"Category.{category}", f"0xFF{color.upper()}"]
            parts.append(f'"{path}"' if path else "null")
            parts += [f'"{alias}"' for alias in aliases]
            out.append(f"    KnownService({', '.join(parts)}),")
    target = pathlib.Path(__file__).parent.parent / (
        "app/src/main/java/lk/senevilabs/subztrack/data/model/KnownServices.kt")
    target.write_text(
        "package lk.senevilabs.subztrack.data.model\n\n"
        f"// Generated by tools/generate_known_services.py from Simple Icons {version} (CC0). Do not edit.\n"
        "// The logos are trademarks of their owners, used here only to identify the services.\n"
        '@Suppress("MaxLineLength")\n'
        "internal val KnownServices = listOf(\n" + "\n".join(out) + "\n)\n", "utf-8", newline="\n")
    print(len(out), "services,", logos, "logos,", size // 1024, "KB")
    print("\n".join(problems))


def slug(title):
    swaps = {"+": "plus", ".": "dot", "&": "and"}
    return re.sub(r"[^a-z0-9]", "", "".join(swaps.get(c, c) for c in title.lower()))


main(sys.argv[1])
