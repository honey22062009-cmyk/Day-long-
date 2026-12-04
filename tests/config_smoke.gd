extends Node

const MatchConfigScript = preload("res://scripts/managers/match_config.gd")


func _ready() -> void:
	var match_config: Node = get_node_or_null("/root/MatchConfig")
	var level_catalog: Node = get_node_or_null("/root/LevelCatalog")
	var all_ok: bool = true

	if match_config == null:
		push_error("MatchConfig autoload is missing.")
		all_ok = false
	if level_catalog == null:
		push_error("LevelCatalog autoload is missing.")
		all_ok = false

	if all_ok:
		for count in [2, 4, 6, 8]:
			if not MatchConfigScript.is_valid_rider_count(count):
				push_error("Rider count should be accepted: %d" % count)
				all_ok = false

		if MatchConfigScript.is_valid_rider_count(3):
			push_error("Unsupported rider count 3 was accepted.")
			all_ok = false

		var levels: Array = level_catalog.call("get_levels")
		if levels.size() != 4:
			push_error("Expected exactly four initial level catalogue entries.")
			all_ok = false

		var neon_grid: Dictionary = level_catalog.call("get_level", "neon_grid")
		if not neon_grid.has("id"):
			push_error("NEON GRID catalogue entry is missing.")
			all_ok = false

		if bool(level_catalog.call("is_level_available", "neon_grid")):
			push_error("A Phase 1 preview level must not be marked playable.")
			all_ok = false

		if not bool(match_config.call("is_configuration_valid")):
			push_error("Default Phase 1 match configuration should be valid.")
			all_ok = false

	if all_ok:
		print("NEON CYCLE CONFIG SMOKE TESTS: PASS")
		get_tree().quit(0)
	else:
		get_tree().quit(1)
