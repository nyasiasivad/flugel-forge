scoreboard players add #r flugel 1
particle minecraft:end_rod ~ ~ ~ 0 0 0 0 1 force
particle minecraft:electric_spark ~ ~ ~ 0.05 0.05 0.05 0 1 force
execute as @e[distance=..1.2,tag=!flugel_caster,tag=!flugel_hit,type=!minecraft:item,type=!minecraft:experience_orb,type=!minecraft:marker,type=!minecraft:armor_stand] run function flugel:hit
execute if score #r flugel matches ..60 if block ~ ~ ~ #flugel:passable positioned ^ ^ ^0.5 run function flugel:ray
