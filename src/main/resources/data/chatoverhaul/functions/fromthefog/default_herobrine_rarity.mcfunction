# New worlds only, after watching:main/reload finishes its Auto Config reset.
# From The Fog 1.9.2 watching:config/sighting_chance/{2_uncommon,3_rare}.
# Change only the stock initial value, without opening the player config UI.
execute if score autoConfig ftf.configOptions matches 0 if score sightingChanceConfig ftf.configOptions matches 2 run scoreboard players set sightingChanceConfig ftf.configOptions 3
