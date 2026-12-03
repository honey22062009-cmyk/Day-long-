extends BaseScreen


func _ready() -> void:
	super._ready()
	var page := create_page_layout()
	add_header(page, "SETTINGS", "DISPLAY, AUDIO, PERFORMANCE AND ACCESSIBILITY")
	var scroll := ScrollContainer.new()
	scroll.size_flags_vertical = Control.SIZE_EXPAND_FILL
	page.add_child(scroll)
	var columns := HFlowContainer.new()
	columns.size_flags_horizontal = Control.SIZE_EXPAND_FILL
	columns.add_theme_constant_override("h_separation", 14)
	columns.add_theme_constant_override("v_separation", 14)
	scroll.add_child(columns)

	var audio_panel := UIFactory.make_panel(Vector2(300, 0), UIFactory.CYAN)
	audio_panel.size_flags_horizontal = Control.SIZE_EXPAND_FILL
	columns.add_child(audio_panel)
	var audio := make_card_body(audio_panel, 11)
	audio.add_child(UIFactory.make_section_title("AUDIO"))
	_add_slider(audio, "MASTER VOLUME", "master_volume")
	_add_slider(audio, "MUSIC VOLUME", "music_volume")
	_add_slider(audio, "SOUND EFFECTS", "sfx_volume")
	_add_slider(audio, "UI SOUNDS", "ui_volume")
	_add_toggle(audio, "MUTE ALL AUDIO", "mute_all_audio")

	var graphics_panel := UIFactory.make_panel(Vector2(300, 0), UIFactory.BLUE)
	graphics_panel.size_flags_horizontal = Control.SIZE_EXPAND_FILL
	columns.add_child(graphics_panel)
	var graphics := make_card_body(graphics_panel, 10)
	graphics.add_child(UIFactory.make_section_title("GRAPHICS & PERFORMANCE"))
	_add_option(graphics, "GRAPHICS QUALITY", "graphics_quality", ["LOW", "MEDIUM", "HIGH"])
	_add_toggle(graphics, "GLOW EFFECTS", "glow_enabled")
	_add_option(graphics, "PARTICLE QUALITY", "particle_quality", ["LOW", "MEDIUM", "HIGH"])
	_add_option(graphics, "SHADOW QUALITY", "shadow_quality", ["OFF", "LOW", "MEDIUM", "HIGH"])
	_add_option(graphics, "FRAME RATE TARGET", "fps_target", [30, 60])
	_add_toggle(graphics, "REDUCED EFFECTS", "reduced_effects")
	_add_toggle(graphics, "BATTERY-FRIENDLY MODE", "battery_saver")

	var access_panel := UIFactory.make_panel(Vector2(300, 0), UIFactory.CYAN)
	access_panel.size_flags_horizontal = Control.SIZE_EXPAND_FILL
	columns.add_child(access_panel)
	var access := make_card_body(access_panel, 11)
	access.add_child(UIFactory.make_section_title("DISPLAY & ACCESSIBILITY"))
	_add_slider(access, "UI SCALE", "ui_scale", 0.85, 1.15)
	if not OS.has_feature("mobile"):
		_add_toggle(access, "FULL-SCREEN WINDOW", "fullscreen")
	else:
		access.add_child(UIFactory.make_label("FULL-SCREEN PRESENTATION: ALWAYS ON", 11, UIFactory.MUTED))
	access.add_child(UIFactory.make_label("ORIENTATION: LANDSCAPE LOCKED", 11, UIFactory.CYAN))
	_add_toggle(access, "REDUCE UI MOTION", "reduce_motion")
	_add_toggle(access, "REDUCE FLASHING", "reduce_flashing")
	_add_toggle(access, "HIGH-CONTRAST UI", "high_contrast")
	_add_toggle(access, "UI SOUND FEEDBACK", "ui_sounds_enabled")


func _add_slider(parent: VBoxContainer, title_text: String, setting_key: String, minimum: float = 0.0, maximum: float = 1.0) -> void:
	var row := VBoxContainer.new()
	row.add_theme_constant_override("separation", 4)
	parent.add_child(row)
	row.add_child(UIFactory.make_label(title_text, 11, UIFactory.TEXT))
	var slider := HSlider.new()
	slider.min_value = minimum
	slider.max_value = maximum
	slider.step = 0.01
	slider.value = float(SettingsManager.get_setting(setting_key, 1.0))
	slider.custom_minimum_size = Vector2(0, 22)
	row.add_child(slider)
	var value_label := UIFactory.make_label("%.0f%%" % (slider.value * 100.0), 10, UIFactory.MUTED)
	row.add_child(value_label)
	slider.value_changed.connect(func(value: float) -> void:
		SettingsManager.set_setting(setting_key, value)
		value_label.text = "%.0f%%" % (value * 100.0)
	)


func _add_toggle(parent: VBoxContainer, title_text: String, setting_key: String) -> void:
	var row := HBoxContainer.new()
	row.add_theme_constant_override("separation", 8)
	parent.add_child(row)
	var label := UIFactory.make_label(title_text, 11, UIFactory.TEXT)
	label.size_flags_horizontal = Control.SIZE_EXPAND_FILL
	row.add_child(label)
	var toggle := UIFactory.make_button("", UIFactory.BLUE, Vector2(76, 34))
	toggle.toggle_mode = true
	toggle.button_pressed = bool(SettingsManager.get_setting(setting_key, false))
	toggle.text = "ON" if toggle.button_pressed else "OFF"
	toggle.add_theme_font_size_override("font_size", 11)
	toggle.toggled.connect(func(enabled: bool) -> void:
		SettingsManager.set_setting(setting_key, enabled)
		toggle.text = "ON" if enabled else "OFF"
		AudioManager.play_ui_click()
	)
	row.add_child(toggle)


func _add_option(parent: VBoxContainer, title_text: String, setting_key: String, choices: Array) -> void:
	var row := VBoxContainer.new()
	row.add_theme_constant_override("separation", 4)
	parent.add_child(row)
	row.add_child(UIFactory.make_label(title_text, 11, UIFactory.TEXT))
	var option := OptionButton.new()
	option.custom_minimum_size = Vector2(0, 38)
	option.size_flags_horizontal = Control.SIZE_EXPAND_FILL
	for choice in choices:
		option.add_item(str(choice))
	var current_value: String = str(SettingsManager.get_setting(setting_key, choices[0]))
	for index in range(choices.size()):
		if str(choices[index]) == current_value:
			option.select(index)
	option.item_selected.connect(func(index: int) -> void:
		SettingsManager.set_setting(setting_key, choices[index])
		AudioManager.play_ui_click()
	)
	row.add_child(option)
