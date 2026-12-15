# SmartAutoPassword

The mod remembers your server password and then enters it for you with a command. Passwords are not stored in plain text: characters are replaced and then everything is encoded in Base64.

## What's new in 0.8

- Supports Minecraft 1.20.1–1.21.11 (Fabric)
- Commands now start with `/`, and Tab autocomplete works.
- Added languages. You can add your own language.
- Passwords and settings live in `config/SmartAutoPassword`.
- Auto-login: when AutoPassword is on, the mod enters the saved password by itself as soon as the server sends a chat hint with `/login`, `/reg`, `/register` or `/l`.

## Commands

- `/sap ap` - turn AutoPassword on or off. Short version: `/ap`.
- `/sap pass` - log in with the saved password. Short version: `/spass`.
- `/sap reg [length]` - register with a random password. Length is optional, 14 by default. Short version: `/sreg`.
- `/sap yes` - save the password the mod offered to save.
- `/sap no` - don't save the password.
- `/sap lang` - show the current language and the available ones.
- `/sap lang <language>` - change the language. For example: `/sap lang ru`.
- `/sap customlang <name> [base]` - create your own language.

## How passwords are saved

When you type `/login <password>` or `/register <password>` in chat, the mod remembers the password and asks whether to save it.

Answer `/sap yes` to save it or `/sap no` to skip saving.

If a password for this server is already saved, the mod will just say so.

## Auto-login from server messages

When AutoPassword is on (`/sap ap` or `/ap`) and a password is already saved for the current server, the mod watches chat. As soon as the server sends a message with a `/login`, `/reg`, `/register` or `/l` hint, the mod sends `/login <password>` by itself after 0.2 seconds.

The mod does nothing if AutoPassword is off, no password is saved for the server, or you are not on a server yet. A repeated auto-login happens at most once every 10 seconds, so a failed login message cannot cause an endless loop.

## Languages

The mod currently includes:

- `en` - English
- `fr` - French
- `de` - German
- `ru` - Russian
- `uk` - Ukrainian
- `pl` - Polish
- `es` - Spanish

On the first launch, the mod picks your system language. If the mod doesn't have that language, it uses English.

In a language file, you can put several names for the language in the `code` line, separated by commas. For example:

```
code=en,english,eng
```

Then you can switch to the language using any of them:

```
/sap lang en
/sap lang english
/sap lang eng
```

## Your own language

You can create your own language like this:

```
/sap customlang example ru
```

The mod will create an `example_lang.txt` file based on Russian. Open it, translate the lines and enable the language:

```
/sap lang example
```

If you don't pass the second argument, the current language is used as the base.

## Official download links

https://modrinth.com/mod/autopassword

## Other places it was published

https://www.modpackindex.com/mod/60256/smartautopassword

https://openeye.openmods.info/mod/smartpassword

https://minecraft-club.ru/?mod=autopassword

https://sodamc.com/59714-10092401.html

https://www.zitbbs.com/thread-21180-1-1.html

https://metamods.net/mods/autopassword / https://metamods.ru/mods/autopassword

## Files and configs

Everything lives in your Minecraft folder:

```
config/SmartAutoPassword
```

It contains these files:

- `AutoPassword.on.top` - saved passwords in the form `Nick:Server:Password`.
- `config.ap` - mod settings: whether AutoPassword is on and which language is selected.
- `lang/` - your own languages.

If the mod used to store files in `C:\PlintoUtilsCfg\AutoPassword`, on the first launch it will copy them to the new folder automatically. The old files stay where they are.

`config.ap` looks something like this:

```
enabled=false
lang=ru
```

The password is not stored in plain text but in the mod's encryption format. If the format ever changes, old passwords may stop being readable. That's why it's a good idea to keep a copy of `AutoPassword.on.top`.

To delete a password, just remove the matching line from `AutoPassword.on.top`.

Your own language is saved in `lang/<name>_lang.txt`. It's plain text with lines in the form `KEY=value`.

Lines that start with `#` are ignored by the mod. They are comments.

Use `\n` to insert a line break inside a message.

When the mod creates a custom language, the file looks something like this:

```
# SmartAutoPassword custom language
# Edit the messages below, then switch with /sap lang example
# Lines starting with # are comments. Use \n for a line break.
# Aliases can be separated by commas, for example: code=example,ex,eg

code=example
name=example
base=ru
TOGGLE_ON=AutoPassword enabled
TOGGLE_OFF=AutoPassword disabled
...
```

What each part means:

- `code` - the language code and its names, separated by commas.
- `name` - what the language is called in the list.
- `base` - which language the lines were taken from.
- the remaining lines - the mod's messages.

You can add your own names for the language to `code`, separated by commas:

```
code=example,ex,eg
```

Then the language can be enabled with any of these commands:

```
/sap lang example
/sap lang ex
/sap lang eg
```

The mod can save your accounts on a server if you downloaded a malicious mod before logging in. But if the password file itself is stolen, your accounts will still be at risk.
