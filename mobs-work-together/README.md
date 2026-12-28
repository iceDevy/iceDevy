# Mobs Work Together

Minecraft mod that gives mobs a smarter AI, so they hunt you as a team.

Download: https://www.curseforge.com/minecraft/mc-mods/mobs-work-together

This is the source of version 1.0.1. The code is written for Minecraft 26.3. The other versions (1.20.1 to 26.4) come from the same files: the `//#if MC >= ...` comments mark the lines that change.

It's game AI, not an LLM. Nothing connects to the internet.

## Where to look

- `team/` who is in a team, what they know, who does what, and hearing (`Ears.java`)
- `play/` one class for every trick, like `DeadLadder.java` or `BabyToss.java`
- `wild/` animals and villagers
- `mixin/` the places where the mod hooks into the game

There is no Gradle project in here yet, so it doesn't build out of the box.

## License

All rights reserved. You can read the code, but please don't reupload it or use it in your own mod without asking.
