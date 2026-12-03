extends Node

signal configuration_changed

const RIDER_COUNTS: Array[int] = [2, 4, 6, 8]
const SAVE_PATH: String = "user://neon_cycle_match.cfg"

var selected_mode: String = "solo_practice"
var selected_level_id: String = "neon_grid"
var total_riders: int = 8
var local_human_players: int = 1
var ai_riders: int = 7
var connected_online_players: int = 0
var match_duration: String = "STANDARD"


func _ready() -> void:
	_load_configuration()


static func is_valid_rider_count(value: int) -> bool:
	return RIDER_COUNTS.has(value)


func set_mode(value: String) -> void:
	if value not in ["solo_practice", "ai_battle", "online_multiplayer"]:
		return
	selected_mode = value
	_save_configuration()
	configuration_changed.emit()


func set_total_riders(value: int) -> bool:
	if not is_valid_rider_count(value):
		return false
	total_riders = value
	local_human_players = mini(local_human_players, total_riders)
	ai_riders = maxi(total_riders - local_human_players - connected_online_players, 0)
	_save_configuration()
	configuration_changed.emit()
	return true


func set_level(level_id: String) -> bool:
	if LevelCatalog.get_level(level_id).is_empty():
		return false
	selected_level_id = level_id
	_save_configuration()
	configuration_changed.emit()
	return true


func set_match_duration(value: String) -> void:
	if value not in ["SHORT", "STANDARD", "LONG", "ENDURANCE"]:
		return
	match_duration = value
	_save_configuration()
	configuration_changed.emit()


func is_configuration_valid() -> bool:
	return is_valid_rider_count(total_riders) and not LevelCatalog.get_level(selected_level_id).is_empty() and selected_mode == "solo_practice"


func get_summary() -> Dictionary:
	return {
		"mode": selected_mode,
		"level_id": selected_level_id,
		"total_riders": total_riders,
		"local_human_players": local_human_players,
		"ai_riders": ai_riders,
		"connected_online_players": connected_online_players,
		"match_duration": match_duration
	}


func _load_configuration() -> void:
	var config := ConfigFile.new()
	var has_saved_configuration: bool = config.load(SAVE_PATH) == OK
	var default_riders: int = int(SettingsManager.get_setting("default_rider_count", 8))
	if not is_valid_rider_count(default_riders):
		default_riders = 8
	var default_mode: String = String(SettingsManager.get_setting("default_match_mode", "solo_practice"))
	if default_mode not in ["solo_practice", "ai_battle", "online_multiplayer"]:
		default_mode = "solo_practice"
	var default_level: String = String(SettingsManager.get_setting("default_arena", "neon_grid"))
	if LevelCatalog.get_level(default_level).is_empty():
		default_level = "neon_grid"

	total_riders = default_riders
	selected_mode = default_mode
	selected_level_id = default_level
	match_duration = String(SettingsManager.get_setting("default_match_duration", "STANDARD"))
	if has_saved_configuration:
		if bool(SettingsManager.get_setting("remember_player_count", true)):
			var saved_riders: int = int(config.get_value("match", "total_riders", default_riders))
			total_riders = saved_riders if is_valid_rider_count(saved_riders) else default_riders
		if bool(SettingsManager.get_setting("remember_level", true)):
			selected_level_id = String(config.get_value("match", "selected_level_id", default_level))
		selected_mode = String(config.get_value("match", "selected_mode", default_mode))
		match_duration = String(config.get_value("match", "match_duration", match_duration))
		if selected_mode not in ["solo_practice", "ai_battle", "online_multiplayer"]:
			selected_mode = default_mode
		if match_duration not in ["SHORT", "STANDARD", "LONG", "ENDURANCE"]:
			match_duration = "STANDARD"
	if LevelCatalog.get_level(selected_level_id).is_empty():
		selected_level_id = default_level
	local_human_players = 1
	connected_online_players = 0
	ai_riders = maxi(total_riders - 1, 0)


func _save_configuration() -> void:
	var config := ConfigFile.new()
	config.set_value("match", "total_riders", total_riders)
	config.set_value("match", "selected_mode", selected_mode)
	config.set_value("match", "selected_level_id", selected_level_id)
	config.set_value("match", "match_duration", match_duration)
	config.save(SAVE_PATH)
