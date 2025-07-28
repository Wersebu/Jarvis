AI Assistant for Minecraft Server

Working global:
- [x] Autoupdate BlackListed Worlds
- [x] Handle Funny DeathMessage (only players having permission "jarvis.funnydeathmessage.on")
- [x] AI can be pinged in minecraft chat by using "@jarvis" in chat message it will look for last not answered question and try to answer it

Discord:
- [x] Players can report another players by using "/jarvis report" then it will send discord webhook "Who reported? Who got reported? Reported reason? Date of report? Time of report? Times of total reports for reported player no more discord tickets surly you can still use them ;) 
- [x] AI will send Discord Webhook when player gets muted by Jarvis including players full message date time and surly player name 
- [x] AI will send Discord Webhook when it will update blacklisted worlds

AI Player Chat:
- [x] Command /jarvis to start talking to AI Player Mode
- [x] Remember AI & Player Thread
- [x] Log to Local Plugin Files AI & Players conversation
- [x] AI Knows Player Location when Talking
- [x] AI Knows Player inventory when Talking
- [x] AI Knows Player placeholder %vault_eco_balance_formatted%
- [x] AI Knows Player placeholder %wersetokens_amount%
- [x] AI Knows Player placeholder %player_first_join_date%
- [x] AI Knows Player placeholder %beautyquests_started_ordered_1%
- [x] AI Knows Player active effects 
- [x] AI Knows server date and time

AI Admin Chat:
- [x] AI Knows server date and time
- [x] AI Knows inventory of all online players
- [x] AI Knows active effects of all online players
- [x] AI Knows is any online player is muted if yes how much time left to unmute
- [x] AI Knows Active BeautyQuest Quest title and description for all online players
- [x] Command /jarvis to start talking to AI Admin Mode (Admin mode permission "jarvis.op")
- [x] Remember AI & Admin Thread

Commands:
- jarvis <- Toggle Player or Admin AI chat
- jarvis report <- Players can report another Player
- jarvis removethread <player name> <- Admin Command to remove players active treats (AI will forget everythink all conversation should be use when you will change for example system message)

SoftDependPlugins but highly recommended for better experience :
- [x] Vault (Economy for the server)
- [x] Essentials (Is player muted etc.)
- [x] PlaceholderAPI (Reading placeholders from plugins)
- [x] WerseTokens (Adding tokens for the server AI will know players token amount)
- [x] Vulcan (AI will know type of player minecraft luncher only of admin chat so if admin will ask who could use cheats on server AI will get lunchers like forge etc.)

Future updates:
- [ ] AI will have option to handle funny death messages depends on world name (Lets say you will have dungeon world and you dont need to send player biome or mobs close to player when he died)
- [ ] AI will be able to create goodnes points depends on how helpful each player was in one day it will give players points if he helps another players and take points from player when he was bad for another players 
- [ ] Jarvis will be able to used on more AI models no only on openAI platform
- [ ] Jarvis will be able to get backup AI (if lets say openAI will get problems like atacks or technical timeout Jarvis will swtich to another AI model lets say grox AI to continue working fine on server)
