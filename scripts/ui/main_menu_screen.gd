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
	page.add_child(top)
	var brand := UIFactory.make_label("NEON CYCLE", 16, UIFactory.CYAN)
	top.add_child(brand)
	var spacer := Control.new()
	spacer.size_flags_horizontal = Control.SIZE_EXPAND_FILL
	top.add_child(spacer)
	var profile := UIFactory.make_label("GUEST RIDER   /   ID 0001", 12, UIFactory.MUTED)
	profile.horizontal_alignment = HORIZONTAL_ALIGNMENT_RIGHT
	top.add_child(profile)

	var body := HBoxContainer.new()
	body.size_flags_vertical = Control.SIZE_EXPAND_FILL
	body.add_theme_constant_override("separation", 26)
	page.add_child(body)

	var menu_column := VBoxContainer.new()
	menu_column.custom_minimum_size = Vector2(330, 0)
	menu_column.add_theme_constant_override("separation", 11)
	body.add_child(menu_column)
	var title := UIFactory.make_label("ENTER THE GRID", 29, UIFactory.TEXT)
	menu_column.add_child(title)
	menu_column.add_child(UIFactory.make_label("CHOOSE YOUR NEXT RUN", 11, UIFactory.MUTED))
	_add_navigation_button(menu_column, "PLAY", "play", UIFactory.CYAN)
	_add_navigation_button(menu_column, "LEVELS", "levels", UIFactory.BLUE)
	_add_navigation_button(menu_column, "SETTINGS", "settings", UIFactory.BLUE)
	_add_navigation_button(menu_column, "OPTIONS", "options", UIFactory.BLUE)

	var hero := UIFactory.make_panel(Vector2(0, 0), UIFactory.CYAN)
	hero.size_flags_horizontal = Control.SIZE_EXPAND_FILL
	hero.size_flags_vertical = Control.SIZE_EXPAND_FILL
	body.add_child(hero)
	var hero_content := make_card_body(hero, 17)
	hero_content_alignment(hero_content)
	var hero_tag := UIFactory.make_label("01  /  FOUNDATION BUILD", 12, UIFactory.CYAN)
	hero_content_alignment_add(hero_content, hero_tag)
	var hero_title := UIFactory.make_label("THE GRID\nIS WAITING.", 42, UIFactory.TEXT)
	hero_title.size_flags_vertical = Control.SIZE_EXPAND_FILL
	hero_content_alignment_add(hero_content, hero_title)
	var hero_copy := UIFactory.make_label("A new light-cycle system is coming online. Configure your riders, explore the prototype levels, and prepare for the arena.", 15, UIFactory.MUTED)
	hero_copy.custom_minimum_size = Vector2(360, 70)
	hero_content_alignment_add(hero_content, hero_copy)
	var replay := UIFactory.make_button("REPLAY CINEMATIC INTRO", UIFactory.CYAN, Vector2(250, 46))
	replay.pressed.connect(func() -> void:
		AudioManager.play_confirm()
		replay_requested.emit()
	)
	hero_content_alignment_add(hero_content, replay)

	var footer := HBoxContainer.new()
	page.add_child(footer)
	_audio_button = UIFactory.make_button(_audio_button_text(), UIFactory.BLUE, Vector2(160, 40))
	_audio_button.add_theme_font_size_override("font_size", 12)
	_audio_button.pressed.connect(_toggle_audio)
	footer.add_child(_audio_button)
	var footer_spacer := Control.new()
	footer_spacer.size_flags_horizontal = Control.SIZE_EXPAND_FILL
	footer.add_child(footer_spacer)
	footer.add_child(UIFactory.make_label("VERSION 0.1.0  •  ANDROID", 11, UIFactory.MUTED))
	var quit_button := UIFactory.make_button("EXIT", UIFactory.RED, Vector2(100, 40))
	quit_button.add_theme_font_size_override("font_size", 12)
	quit_button.pressed.connect(func() -> void:
		AudioManager.play_ui_click()
		exit_requested.emit()
	)
	footer.add_child(quit_button)


func _add_navigation_button(parent: VBoxContainer, title_text: String, destination: String, accent: Color) -> void:
	var button := UIFactory.make_button(title_text, accent, Vector2(300, 54))
	button.alignment = HORIZONTAL_ALIGNMENT_LEFT
	button.modulate.a = 0.0
	button.pressed.connect(func() -> void:
		AudioManager.play_ui_click()
		navigation_requested.emit(destination)
	)
	parent.add_child(button)
	var entrance := create_tween()
	entrance.tween_interval(float(_button_sequence) * 0.075)
	entrance.tween_property(button, "modulate:a", 1.0, 0.20).set_trans(Tween.TRANS_CUBIC).set_ease(Tween.EASE_OUT)
	_button_sequence += 1


func _audio_button_text() -> String:
	return "SOUND: OFF" if AudioManager.is_muted() else "SOUND: ON"


func _toggle_audio() -> void:
	AudioManager.set_muted(not AudioManager.is_muted())
	_audio_button.text = _audio_button_text()
	AudioManager.play_ui_click()


func hero_content_alignment(column: VBoxContainer) -> void:
	column.alignment = BoxContainer.ALIGNMENT_CENTER


func hero_content_alignment_add(parent: VBoxContainer, child: Control) -> void:
	parent.add_child(child)
