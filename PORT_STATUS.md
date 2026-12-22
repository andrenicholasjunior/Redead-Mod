# Bedrock-to-Java port status

| Bedrock feature/source | Java port status |
|---|---|
| `RP/models/entity/redead.geo.json` | Copied to GeckoLib 5 model path |
| `RP/animations/redead.animation.json` | Copied to GeckoLib 5 animation path; Java controller selects idle/rest/walk/attack/death clips |
| `RP/textures/entity/zombie/Redead.png` | Copied to active ReDead texture path |
| ReDead WAV sound files | Converted to OGG and registered in `sounds.json` |
| `BP/entities/Redead.json` | Recreated partially: 60 HP, movement, resistance, player targeting, melee AI, scream cue |
| `BP/spawn_rules/redead.json` | Not yet recreated; use summon command or spawn egg |
| Bedrock loot tables/equipment | Not yet recreated |
| `RP/textures/entity/zombie/Gibdo.png` | Preserved as an unused texture; Gibdo entity/variant still pending |
| ReDead Mask model and textures | Preserved as reference assets; Java wearable item and HUD overlay still pending |
| Bedrock animation controller and command functions | Replaced in part by the Java GeckoLib animation controller; latch and cleanup logic still pending |
