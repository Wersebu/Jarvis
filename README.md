# 🤖 Jarvis – AI Assistant for Minecraft Server (FrytaCraft.pl)

Jarvis is an intelligent assistant for your Minecraft server, powered by OpenAI API.  
It helps players, chats directly in-game, sends Discord notifications, and assists admins with moderation.

---

## 🌍 Global Features

- ✅ **Auto-update Blacklisted Worlds**
- ✅ **Funny Death Messages** *(for players with permission `jarvis.funnydeathmessage.on`)*
- ✅ **Chat Ping** – mention `@jarvis` in chat to ask AI questions directly

---

## 💬 Discord Integration

- ✅ **Player Reports** – `/jarvis report`  
  🔗 Sends a webhook including:
    - Reporter name
    - Reported player name
    - Reason, date, and time
    - Total report count for that player

- ✅ **Mute Notifications** – AI sends a Discord webhook when a player is muted
- ✅ **Blacklist Updates** – AI sends a webhook when blacklisted worlds are updated

---

## 🧠 AI Player Chat

- ✅ Command `/jarvis` – start a conversation with AI in **Player Mode**
- ✅ AI remembers player conversations
- ✅ Conversations logged to local plugin files
- ✅ AI knows:
    - 📍 **Player location**
    - 🎒 **Inventory**
    - 💰 `%vault_eco_balance_formatted%`
    - 🪙 `%wersetokens_amount%`
    - 📆 `%player_first_join_date%`
    - 🗺️ `%beautyquests_started_ordered_1%`
    - ✨ **Active potion effects**
    - 🕒 **Current server date & time**

---

## 🛠️ AI Admin Chat

- ✅ Command `/jarvis` – start a conversation in **Admin Mode** *(permission: `jarvis.op`)*
- ✅ AI remembers admin conversations
- ✅ AI has access to:
    - 📦 **Inventories of all online players**
    - ✨ **Active potion effects**
    - 🔇 **Mute status for each player (with remaining time)**
    - 📜 **Active BeautyQuest titles and descriptions for all players**
    - 🕒 **Current server date & time**

---

## 🧾 Commands

```bash
/jarvis                         # Start AI chat (Player or Admin mode)
/jarvis report                   # Report another player
/jarvis removethread <player>    # Admin command to reset AI conversation with a player
```

## 🧾 Permissions

```bash
jarvis.funnydeathmessage.on      # Enable AI generate death message for player after death including biome world players inventory etc.
jarvis.op                        # User will be able to use administator mode of AI conversation, Get info about TPS drop explained why, and will be able to use /jarvis removethread <player>
```
---
## 🔌 Recommended Plugins (Soft Dependencies)
✅ Vault (Economy system)

✅ Essentials (Mute status handling)

✅ PlaceholderAPI (Reads placeholders from other plugins)

✅ WerseTokens (AI reads player’s token amount)

✅ Vulcan (AI can detect Minecraft launcher type – admin chat only)

---
## 🚀 Future Updates

- [ ] Contextual funny death messages based on world name
- [ ] "Goodness Points" system – rewarding helpful players and penalizing harmful actions
- [ ] Support for multiple AI models (not only OpenAI)
- [ ] Backup AI – automatic failover to another AI model in case of OpenAI downtime

