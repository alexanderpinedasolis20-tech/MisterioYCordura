tellraw @s {"rawtext":[{"text":"§4[MISTERIO Y CORDURA] §7La noche no está vacía. Vigila tu cordura."}]}
scoreboard objectives add myc_cordura dummy "Cordura"
scoreboard players add @s myc_cordura 100
give @s compass 1
