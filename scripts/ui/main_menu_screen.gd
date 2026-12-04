extends BaseScreen

signal navigation_requested(destination: String)
signal replay_requested
signal exit_requested

var _audio_button: Button
var _button_sequence: int = 0


func _ready() -> void:
	super._ready()
	var page := create_page_layout()
	var top := HBoxContainer.new()
	top.add_theme_constant_override("separation", 12)
	page.add_child(top)
	var brand := UIFactory.make_label("NC  /  NEON CYCLE", 15, UIFactory.CYAN)
	top.add_child(brand)
	var spacer := Control.new()
	spacer.size_flags_horizontal = Control.SIZE_EXPAND_FILL
	top.add_child(spacer)
	top.add_child(UIFactory.make_label("PRE-ALPHA BUILD 0.1.0", 10, UIFactory.MUTED))

	var body := HBoxContainer.new()
	body.size_flags_vertical = Control.SIZE_EXPAND_FILL
	body.add_theme_constant_override("separation", 22)
	page.add_child(body)

	var menu_panel := UIFactory.make_panel(Vector2(310, 0), UIFactory.CYAN)
	menu_panel.size_flags_vertical = Control.SIZE_EXPAND_FILL
	body.add_child(menu_panel)
	var menu_column := make_card_body(menu_panel, 10)
	menu_column.add_child(UIFactory.make_section_title("MAIN TERMINAL"))
	var title := UIFactory.make_label("SELECT\nYOUR RUN", 34, UIFactory.TEXT)
	menu_column.add_child(title)
	menu_column.add_child(UIFactory.make_label("Choose a destination.", 12, UIFactory.MUTED))
	var separator := ColorRect.new()
	separator.color = Color("#203A4A")
	separator.custom_minimum_size.y = 1
	menu_column.add_child(separator)
	_add_navigation_button(menu_column, "01     PLAY", "play", UIFactory.CYAN)
	_add_navigation_button(menu_column, "02     LEVELS", "levels", UIFactory.BLUE)
	_add_navigation_button(menu_column, "03     SETTINGS", "settings", UIFactory.BLUE)
	_add_navigation_button(menu_column, "04     OPTIONS", "options", UIFactory.BLUE)
	var menu_spacer := Control.new()
	menu_spacer.size_flags_vertical = Control.SIZE_EXPAND_FILL
	menu_column.add_child(menu_spacer)
	menu_column.add_child(UIFactory.make_label("LOCAL BUILD  /  NO ONLINE SERVICES", 9, UIFactory.MUTED))

	var hero := UIFactory.make_panel(Vector2(0, 0), UIFactory.BLUE)
	hero.size_flags_horizontal = Control.SIZE_EXPAND_FILL
	hero.size_flags_vertical = Control.SIZE_EXPAND_FILL
	body.add_child(hero)
	var hero_content := make_card_body(hero, 16)
	hero_content_alignment(hero_content)
	var hero_tag := UIFactory.make_label("SECTOR 01     /     SYSTEM OVERVIEW", 11, UIFactory.CYAN)
	hero_content_alignment_add(hero_content, hero_tag)
	var hero_title := UIFactory.make_label("THE GRID\nIS WAITING.", 54, UIFactory.TEXT)
	hero_content_alignment_add(hero_content, hero_title)
	var hero_copy := UIFactory.make_label("Your machine is ready. The arena is not. Explore the prototype interface while the ride systems are being built.", 14, UIFactory.MUTED)
	hero_content_alignment_add(hero_content, hero_copy)
	var status_row := HBoxContainer.new()
	status_row.add_theme_constant_override("separation", 10)
	hero_content_alignment_add(hero_content, status_row)
	_add_status_chip(status_row, "VISUALS", "ONLINE", UIFactory.GREEN)
	_add_status_chip(status_row, "GAMEPLAY", "IN BUILD", UIFactory.CYAN)
	_add_status_chip(status_row, "MULTIPLAYER", "OFFLINE", UIFactory.MUTED)
	var replay := UIFactory.make_button("REPLAY OPENING SEQUENCE     ↗", UIFactory.CYAN, Vector2(300, 50))
	replay.pressed.connect(func() -> void:
		AudioManager.play_confirm()
		replay_requested.emit()
	)
	hero_content_alignment_add(hero_content, replay)

	var footer := HBoxContainer.new()
	page.add_child(footer)
	_audio_button = UIFactory.make_button(_audio_button_text(), UIFactory.BLUE, Vector2(145, 38))
	_audio_button.add_theme_font_size_override("font_size", 11)
	_audio_button.pressed.connect(_toggle_audio)
	footer.add_child(_audio_button)
	var footer_spacer := Control.new()
	footer_spacer.size_flags_horizontal = Control.SIZE_EXPAND_FILL
	footer.add_child(footer_spacer)
	footer.add_child(UIFactory.make_label("LANDSCAPE  /  ANDROID", 10, UIFactory.MUTED))
	var quit_button := UIFactory.make_button("EXIT", UIFactory.RED, Vector2(90, 38))
	quit_button.add_theme_font_size_override("font_size", 11)
	quit_button.pressed.connect(func() -> void:
		AudioManager.play_ui_click()
		exit_requested.emit()
	)
	footer.add_child(quit_button)


func _add_status_chip(parent: HBoxContainer, title_text: String, state_text: String, accent: Color) -> void:
	var panel := UIFactory.make_panel(Vector2(145, 66), accent)
	panel.size_flags_horizontal = Control.SIZE_EXPAND_FILL
	parent.add_child(panel)
	var content := VBoxContainer.new()
	content.add_theme_constant_override("separation", 3)
	panel.add_child(content)
	content.add_child(UIFactory.make_label(title_text, 9, UIFactory.MUTED))
	content.add_child(UIFactory.make_label(state_text, 13, accent))


func _add_navigation_button(parent: VBoxContainer, title_text: String, destination: String, accent: Color) -> void:
	var button := UIFactory.make_button(title_text, accent, Vector2(260, 54))
	button.alignment = HORIZONTAL_ALIGNMENT_LEFT
	button.modulate.a = 0.0
	button.pressed.connect(func() -> void:
		AudioManager.play_ui_click()
		navigation_requested.emit(destination)
	)
	button.mouse_entered.connect(func() -> void:
		if not bool(SettingsManager.get_setting("reduce_motion", false)):
			var hover := create_tween()
			hover.tween_property(button, "position:x", button.position.x + 4.0, 0.10)
	)
	button.mouse_exited.connect(func() -> void:
		var leave := create_tween()
		leave.tween_property(button, "position:x", 0.0, 0.10)
	parent.add_child(button)
	var entrance := create_tween()
	entrance.tween_interval(float(_button_sequence) * 0.09)
	entrance.tween_property(button, "modulate:a", 1.0, 0.24).set_trans(Tween.TRANS_CUBIC).set_ease(Tween.EASE_OUT)
	_button_sequence += 1


func _audio_button_text() -> String:
	return "SOUND  /  OFF" if AudioManager.is_muted() else "SOUND  /  ON"


func _toggle_audio() -> void:
	AudioManager.set_muted(not AudioManager.is_muted())
	_audio_button.text = _audio_button_text()
	AudioManager.play_ui_click()


func hero_content_alignment(column: VBoxContainer) -> void:
	column.alignment = BoxContainer.ALIGNMENT_CENTER


func hero_content_alignment_add(parent: VBoxContainer, child: Control) -> void:
	parent.add_child(child)
