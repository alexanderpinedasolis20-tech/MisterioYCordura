fill ~-2 ~-1 ~-2 ~2 ~-1 ~2 crying_obsidian
setblock ~ ~ ~ soul_fire
setblock ~1 ~ ~ red_candle
setblock ~-1 ~ ~ red_candle
setblock ~ ~ ~1 red_candle
setblock ~ ~ ~-1 red_candle
playsound mob.wither.spawn @a[r=16] ~ ~ ~ 0.7 0.7
tellraw @a[r=16] {"rawtext":[{"text":"§5El altar ha despertado. No permanezcas aquí demasiado tiempo."}]}
