tag @s add flugel_caster
scoreboard players set #r flugel 0
playsound minecraft:entity.warden.sonic_boom player @a ~ ~ ~ 1 1.6
execute anchored eyes positioned ^ ^ ^1 run function flugel:ray
tag @e[tag=flugel_hit] remove flugel_hit
tag @s remove flugel_caster
