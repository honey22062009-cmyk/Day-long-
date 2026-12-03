extends SceneTree

const MatchConfigScript = preload("res://scripts/managers/match_config.gd")
const LevelCatalogScript = preload("res://scripts/managers/level_catalog.gd")


func _initialize() -> void:
	var config_node = MatchConfigScript.new()
	var catalog_node = LevelCatalogScript.new()
	var all_ok: bool = true
	for count in [2, 4, 6, 8]:
		if not MatchConfigScript.is_valid_rider_count(count):
			push_error("Rider count should be accepted: %d" % count)
			all_ok = false
	if MatchConfigScript.is_valid_rider_count(3):
		push_error("Unsupported rider count 3 was accepted.")
		all_ok = false
	if catalog_node.get_levels().size() != 4:
		push_error("Expected exactly four initial level catalogue entries.")
		all_ok = false
	if not catalog_node.get_level("neon_grid").has("id"):
		push_error("NEON GRID catalogue entry is missing.")
		all_ok = false
	if catalog_node.is_level_available("neon_grid"):
		push_error("A Phase 1 preview level must not be marked playable.")
		all_ok = false
	config_node.free()
	catalog_node.free()
	if all_ok:
		print("NEON CYCLE CONFIG SMOKE TESTS: PASS")
		quit(0)
	else:
		quit(1)
