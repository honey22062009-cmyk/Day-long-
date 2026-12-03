extends Node

const ENTRY_SCREEN = preload("res://scripts/ui/entry_screen.gd")
const LOADING_SCREEN = preload("res://scripts/ui/loading_screen.gd")
const MAIN_MENU_SCREEN = preload("res://scripts/ui/main_menu_screen.gd")
const PLAY_SCREEN = preload("res://scripts/ui/play_screen.gd")
const LEVELS_SCREEN = preload("res://scripts/ui/levels_screen.gd")
const SETTINGS_SCREEN = preload("res://scripts/ui/settings_screen.gd")
const OPTIONS_SCREEN = preload("res://scripts/ui/options_screen.gd")
const CINEMATIC_PATH: String = "res://scenes/intro/cinematic.tscn"

var _screen_layer: CanvasLayer
var _current_screen: Control
var _cinematic: Node3D
var _dialog: ConfirmationDialog


func _ready() -> void:
	_screen_layer = CanvasLayer.new()
	_screen_layer.name = "UIScreenLayer"
	_screen_layer.layer = 10
	add_child(_screen_layer)
	_show_entry_screen()


func _notification(what: int) -> void:
	if what == NOTIFICATION_APPLICATION_PAUSED:
		if is_instance_valid(_dialog):
			_dialog.hide()
		if not is_instance_valid(_cinematic):
			AudioManager.stop_menu_ambience()
	elif what == NOTIFICATION_APPLICATION_RESUMED:
		if not is_instance_valid(_cinematic):
			AudioManager.play_menu_ambience()


func _unhandled_input(event: InputEvent) -> void:
	if not event.is_action_pressed("ui_cancel"):
		return
	if is_instance_valid(_cinematic):
		_on_cinematic_finished()
	elif is_instance_valid(_current_screen):
		if _current_screen.get_script() == MAIN_MENU_SCREEN or _current_screen.get_script() == ENTRY_SCREEN:
			_request_exit()
		elif _current_screen.has_signal("back_requested"):
			_current_screen.emit_signal("back_requested")
	get_viewport().set_input_as_handled()


func _show_entry_screen() -> void:
	AudioManager.stop_menu_ambience()
	var screen: Control = ENTRY_SCREEN.new() as Control
	screen.connect("start_requested", Callable(self, "_on_start_requested"))
	screen.connect("skip_requested", Callable(self, "_show_main_menu"))
	_show_screen(screen)


func _on_start_requested() -> void:
	SettingsManager.mark_intro_seen()
	if bool(SettingsManager.get_setting("auto_play_cinematic", true)):
		_begin_cinematic_load()
	else:
		_show_main_menu()


func _begin_cinematic_load() -> void:
	var screen: Control = LOADING_SCREEN.new() as Control
	screen.connect("resource_loaded", Callable(self, "_on_cinematic_resource_loaded"))
	screen.connect("load_failed", Callable(self, "_on_cinematic_load_failed"))
	_show_screen(screen)
	screen.call("begin_load", CINEMATIC_PATH)


func _on_cinematic_resource_loaded(scene: PackedScene) -> void:
	if is_instance_valid(_current_screen):
		_current_screen.queue_free()
		_current_screen = null
	AudioManager.stop_menu_ambience()
	_cinematic = scene.instantiate() as Node3D
	if _cinematic == null:
		_on_cinematic_load_failed("The loaded cinematic scene could not be instantiated.")
		return
	_cinematic.name = "CinematicIntro"
	_cinematic.connect("finished", Callable(self, "_on_cinematic_finished"))
	add_child(_cinematic)


func _on_cinematic_load_failed(reason: String) -> void:
	_show_main_menu()
	var notice := AcceptDialog.new()
	notice.title = "CINEMATIC UNAVAILABLE"
	notice.dialog_text = reason + "\n\nThe main menu is still available."
	add_child(notice)
	notice.confirmed.connect(notice.queue_free)
	notice.popup_centered(Vector2i(480, 220))


func _on_cinematic_finished() -> void:
	if is_instance_valid(_cinematic):
		_cinematic.queue_free()
	_cinematic = null
	_show_main_menu()


func _show_main_menu() -> void:
	AudioManager.play_menu_ambience()
	var screen: Control = MAIN_MENU_SCREEN.new() as Control
	screen.connect("navigation_requested", Callable(self, "_on_navigation_requested"))
	screen.connect("replay_requested", Callable(self, "_begin_cinematic_load"))
	screen.connect("exit_requested", Callable(self, "_request_exit"))
	_show_screen(screen)


func _on_navigation_requested(destination: String) -> void:
	match destination:
		"play":
			_show_play_screen()
		"levels":
			_show_levels_screen(false)
		"settings":
			_show_settings_screen()
		"options":
			_show_options_screen()


func _show_play_screen() -> void:
	var screen: Control = PLAY_SCREEN.new() as Control
	screen.connect("back_requested", Callable(self, "_show_main_menu"))
	screen.connect("levels_requested", Callable(self, "_show_levels_for_match"))
	_show_screen(screen)


func _show_levels_for_match() -> void:
	_show_levels_screen(true)


func _show_levels_screen(return_to_play: bool = false) -> void:
	var screen: Control = LEVELS_SCREEN.new() as Control
	if return_to_play:
		screen.connect("back_requested", Callable(self, "_show_play_screen"))
	else:
		screen.connect("back_requested", Callable(self, "_show_main_menu"))
	screen.connect("continue_requested", Callable(self, "_show_play_screen"))
	_show_screen(screen)


func _show_settings_screen() -> void:
	var screen: Control = SETTINGS_SCREEN.new() as Control
	screen.connect("back_requested", Callable(self, "_show_main_menu"))
	_show_screen(screen)


func _show_options_screen() -> void:
	var screen: Control = OPTIONS_SCREEN.new() as Control
	screen.connect("back_requested", Callable(self, "_show_main_menu"))
	screen.connect("replay_requested", Callable(self, "_begin_cinematic_load"))
	_show_screen(screen)


func _request_exit() -> void:
	if not bool(SettingsManager.get_setting("confirm_exit", true)):
		get_tree().quit()
		return
	if is_instance_valid(_dialog):
		_dialog.queue_free()
	_dialog = ConfirmationDialog.new()
	_dialog.title = "EXIT NEON CYCLE?"
	_dialog.dialog_text = "Return to the Android home screen?"
	_dialog.ok_button_text = "EXIT"
	add_child(_dialog)
	_dialog.confirmed.connect(func() -> void:
		get_tree().quit()
	)
	_dialog.canceled.connect(_dialog.queue_free)
	_dialog.confirmed.connect(_dialog.queue_free)
	_dialog.popup_centered(Vector2i(420, 180))


func _show_screen(next_screen: Control) -> void:
	if is_instance_valid(_current_screen):
		var previous: Control = _current_screen
		_current_screen = null
		var fade_out := create_tween()
		fade_out.tween_property(previous, "modulate:a", 0.0, 0.13)
		fade_out.tween_callback(previous.queue_free)
	next_screen.modulate.a = 0.0
	_screen_layer.add_child(next_screen)
	_current_screen = next_screen
	var fade_in := create_tween()
	fade_in.tween_property(next_screen, "modulate:a", 1.0, 0.22)
	fade_in.set_trans(Tween.TRANS_CUBIC).set_ease(Tween.EASE_OUT)
