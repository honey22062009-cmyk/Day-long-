extends BaseScreen

signal replay_requested


func _ready() -> void:
	super._ready()
	var page := create_page_layout()
	add_header(page, "OPTIONS", "GAME FLOW AND MATCH PREFERENCES")
	var scroll := ScrollContainer.new()
	scroll.size_flags_vertical = Control.SIZE_EXPAND_FILL
	page.add_child(scroll)
	var content := HFlowContainer.new()
	content.size_flags_horizontal = Control.SIZE_EXPAND_FILL
	content.add_theme_constant_override("h_separation", 16)
	content.add_theme_constant_override("v_separation", 16)
	scroll.add_child(content)

	var general_panel := UIFactory.make_panel(Vector2(300, 0), UIFactory.CYAN)
	general_panel.size_flags_horizontal = Control.SIZE_EXPAND_FILL
	content.add_child(general_panel)
	var general := make_card_body(general_panel, 12)
	general.add_child(UIFactory.make_section_title("GENERAL"))
	_add_toggle(general, "AUTO-PLAY CINEMATIC AFTER START", "auto_play_cinematic")
	_add_toggle(general, "CONFIRM BEFORE EXITING", "confirm_exit")
	_add_toggle(general, "REMEMBER SELECTED LEVEL", "remember_level")
	_add_toggle(general, "REMEMBER RIDER COUNT", "remember_player_count")
	var replay := UIFactory.make_button("REPLAY CINEMATIC NOW", UIFactory.CYAN, Vector2(0, 48))
	replay.size_flags_horizontal = Control.SIZE_EXPAND_FILL
	replay.pressed.connect(func() -> void:
		AudioManager.play_confirm()
		replay_requested.emit()
	)
	general.add_child(replay)

	var match_panel := UIFactory.make_panel(Vector2(300, 0), UIFactory.BLUE)
	match_panel.size_flags_horizontal = Control.SIZE_EXPAND_FILL
	content.add_child(match_panel)
	var match_column := make_card_body(match_panel, 12)
	match_column.add_child(UIFactory.make_section_title("MATCH DEFAULTS"))
	_add_option(match_column, "DEFAULT GAME MODE", "default_match_mode", ["solo_practice", "ai_battle", "online_multiplayer"])
	_add_option(match_column, "DEFAULT RIDER COUNT", "default_rider_count", [2, 4, 6, 8])
	_add_option(match_column, "PREFERRED MATCH LENGTH", "default_match_duration", ["SHORT", "STANDARD", "LONG", "ENDURANCE"])
	_add_option(match_column, "PREFERRED ARENA", "default_arena", ["neon_grid", "cyber_vault", "dark_sector", "core_arena"])

	var future_panel := UIFactory.make_panel(Vector2(300, 0), UIFactory.RED)
	future_panel.size_flags_horizontal = Control.SIZE_EXPAND_FILL
	content.add_child(future_panel)
	var future := make_card_body(future_panel, 10)
	future.add_child(UIFactory.make_section_title("FUTURE GAMEPLAY RULES", UIFactory.RED))
	future.add_child(UIFactory.make_label("These preferences are saved as configuration only. They do not activate gameplay systems in Phase 1.", 11, UIFactory.MUTED))
	_add_option(future, "TRAIL PERSISTENCE", "trail_persistence", ["SHORT", "STANDARD", "LONG", "PERMANENT"])
	_add_toggle(future, "TRAIL COLLISION ELIMINATION", "trail_collision")
	_add_toggle(future, "ARENA BOUNDARIES", "arena_boundaries")
	_add_option(future, "ELIMINATION RULE", "elimination_rule", ["LAST RIDER", "TIMED SURVIVAL", "ROUND POINTS"])
	_add_option(future, "ROUND RESTART", "round_restart", ["MANUAL", "AUTOMATIC"])


func _add_toggle(parent: VBoxContainer, title_text: String, setting_key: String) -> void:
	var row := HBoxContainer.new()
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
