extends Node

signal setting_changed(key: String, value: Variant)

const SAVE_PATH: String = "user://neon_cycle_settings.cfg"
const DEFAULTS: Dictionary = {
	"master_volume": 0.85,
	"music_volume": 0.55,
	"sfx_volume": 0.8,
	"ui_volume": 0.8,
	"mute_all_audio": false,
	"graphics_quality": "HIGH",
	"glow_enabled": true,
	"particle_quality": "MEDIUM",
	"shadow_quality": "MEDIUM",
	"fps_target": 60,
	"reduced_effects": false,
	"battery_saver": false,
	"ui_scale": 1.0,
	"fullscreen": true,
	"reduce_motion": false,
	"reduce_flashing": true,
	"high_contrast": false,
	"ui_sounds_enabled": true,
	"auto_play_cinematic": true,
	"intro_seen": false,
	"confirm_exit": true,
	"remember_level": true,
	"remember_player_count": true,
	"default_match_mode": "solo_practice",
	"default_rider_count": 8,
	"default_match_duration": "STANDARD",
	"default_arena": "neon_grid",
	"trail_persistence": "STANDARD",
	"trail_collision": true,
	"arena_boundaries": true,
	"elimination_rule": "LAST RIDER",
	"round_restart": "MANUAL"
}

var _values: Dictionary = {}


func _ready() -> void:
	load_settings()
	apply_all()


func load_settings() -> void:
	var config := ConfigFile.new()
	var load_error: Error = config.load(SAVE_PATH)
	_values.clear()
	for key in DEFAULTS.keys():
		var fallback: Variant = DEFAULTS[key]
		if load_error == OK:
			_values[key] = config.get_value("settings", key, fallback)
		else:
			_values[key] = fallback
	_apply_all_values()


func save_settings() -> Error:
	var config := ConfigFile.new()
	for key in _values.keys():
		config.set_value("settings", key, _values[key])
	return config.save(SAVE_PATH)


func get_setting(key: String, fallback: Variant = null) -> Variant:
	return _values.get(key, DEFAULTS.get(key, fallback))


func set_setting(key: String, value: Variant, save_now: bool = true) -> void:
	if not DEFAULTS.has(key):
		push_warning("Ignoring unknown setting key: " + key)
		return
	_values[key] = value
	_apply_setting(key, value)
	setting_changed.emit(key, value)
	if save_now:
		save_settings()


func reset_to_defaults() -> void:
	_values = DEFAULTS.duplicate(true)
	_apply_all_values()
	save_settings()
	for key in _values.keys():
		setting_changed.emit(key, _values[key])


func apply_all() -> void:
	_apply_all_values()


func _apply_all_values() -> void:
	for key in _values.keys():
		_apply_setting(String(key), _values[key])


func _apply_setting(key: String, value: Variant) -> void:
	match key:
		"master_volume":
			AudioManager.set_bus_volume("Master", float(value))
		"music_volume":
			AudioManager.set_bus_volume("Music", float(value))
		"sfx_volume":
			AudioManager.set_bus_volume("SFX", float(value))
		"ui_volume":
			AudioManager.set_bus_volume("UI", float(value))
		"mute_all_audio":
			AudioManager.set_muted(bool(value))
		"fps_target", "battery_saver":
			var target: int = 30 if bool(get_setting("battery_saver", false)) else int(get_setting("fps_target", 60))
			Engine.max_fps = clampi(target, 30, 60)
		"fullscreen":
			if not OS.has_feature("mobile"):
				var target_mode: DisplayServer.WindowMode = DisplayServer.WINDOW_MODE_FULLSCREEN if bool(value) else DisplayServer.WINDOW_MODE_WINDOWED
				DisplayServer.window_set_mode(target_mode)


func mark_intro_seen() -> void:
	set_setting("intro_seen", true)
