extends BaseScreen

signal levels_requested

var _summary_label: Label
var _player_buttons: Dictionary = {}


func _ready() -> void:
	super._ready()
	var page := create_page_layout()
	add_header(page, "MATCH CONFIGURATION", "SET THE RIDER COUNT AND CHOOSE A MODE")
	var panels := HBoxContainer.new()
	panels.size_flags_vertical = Control.SIZE_EXPAND_FILL
	panels.add_theme_constant_override("separation", 16)
	page.add_child(panels)

	var mode_panel := UIFactory.make_panel(Vector2(250, 0), UIFactory.CYAN)
	mode_panel.size_flags_horizontal = Control.SIZE_EXPAND_FILL
	panels.add_child(mode_panel)
	var mode_content := make_card_body(mode_panel, 11)
	mode_content.add_child(UIFactory.make_section_title("GAME MODE"))
	var solo := UIFactory.make_button("SOLO PRACTICE", UIFactory.CYAN, Vector2(0, 52))
	solo.size_flags_horizontal = Control.SIZE_EXPAND_FILL
	solo.pressed.connect(_select_mode.bind("solo_practice"))
	mode_content.add_child(solo)
	var ai := UIFactory.make_button("AI BATTLE  /  UPCOMING", UIFactory.MUTED, Vector2(0, 52))
	ai.size_flags_horizontal = Control.SIZE_EXPAND_FILL
	ai.disabled = true
	mode_content.add_child(ai)
	var online := UIFactory.make_button("ONLINE  /  UPCOMING", UIFactory.MUTED, Vector2(0, 52))
	online.size_flags_horizontal = Control.SIZE_EXPAND_FILL
	online.disabled = true
	mode_content.add_child(online)
	mode_content.add_child(UIFactory.make_label("Only Solo Practice is selectable in Phase 1. AI and online services are not implemented.", 11, UIFactory.MUTED))

	var rider_panel := UIFactory.make_panel(Vector2(285, 0), UIFactory.BLUE)
	rider_panel.size_flags_horizontal = Control.SIZE_EXPAND_FILL
	panels.add_child(rider_panel)
	var rider_content := make_card_body(rider_panel, 12)
	rider_content.add_child(UIFactory.make_section_title("TOTAL PARTICIPANTS"))
	rider_content.add_child(UIFactory.make_label("Choose the total rider slots for a future match.", 12, UIFactory.MUTED))
	var count_grid := GridContainer.new()
	count_grid.columns = 2
	count_grid.add_theme_constant_override("h_separation", 9)
	count_grid.add_theme_constant_override("v_separation", 9)
	rider_content.add_child(count_grid)
	for count in MatchConfig.RIDER_COUNTS:
		var count_button := UIFactory.make_button("%d RIDERS" % count, UIFactory.BLUE, Vector2(118, 64))
		count_button.pressed.connect(_select_rider_count.bind(count))
		count_grid.add_child(count_button)
		_player_buttons[count] = count_button
	var human_label := UIFactory.make_label("LOCAL HUMANS: 1\nAI SLOTS: CONFIGURATION ONLY", 11, UIFactory.MUTED)
	rider_content.add_child(human_label)

	var summary_panel := UIFactory.make_panel(Vector2(300, 0), UIFactory.CYAN)
	summary_panel.size_flags_horizontal = Control.SIZE_EXPAND_FILL
	panels.add_child(summary_panel)
	var summary_content := make_card_body(summary_panel, 12)
	summary_content.add_child(UIFactory.make_section_title("MATCH SUMMARY"))
	_summary_label = UIFactory.make_label("", 15, UIFactory.TEXT)
	_summary_label.size_flags_vertical = Control.SIZE_EXPAND_FILL
	summary_content.add_child(_summary_label)
	var choose_level := UIFactory.make_button("CHOOSE LEVEL", UIFactory.BLUE, Vector2(0, 48))
	choose_level.size_flags_horizontal = Control.SIZE_EXPAND_FILL
	choose_level.pressed.connect(func() -> void:
		AudioManager.play_ui_click()
		levels_requested.emit()
	)
	summary_content.add_child(choose_level)
	var start := UIFactory.make_button("START PREVIEW", UIFactory.CYAN, Vector2(0, 58))
	start.size_flags_horizontal = Control.SIZE_EXPAND_FILL
	start.pressed.connect(_show_preview_notice)
	summary_content.add_child(start)

	_refresh()


func _select_mode(mode_id: String) -> void:
	MatchConfig.set_mode(mode_id)
	AudioManager.play_confirm()
	_refresh()


func _select_rider_count(count: int) -> void:
	if MatchConfig.set_total_riders(count):
		AudioManager.play_confirm()
		_refresh()


func _refresh() -> void:
	var selected_level: Dictionary = LevelCatalog.get_level(MatchConfig.selected_level_id)
	_summary_label.text = "MODE\n%s\n\nRIDERS\n%d TOTAL\n%d LOCAL HUMAN\n%d FUTURE AI SLOTS\n\nLEVEL\n%s\n%s\n\nMATCH LENGTH\n%s" % [
		MatchConfig.selected_mode.replace("_", " ").to_upper(),
		MatchConfig.total_riders,
		MatchConfig.local_human_players,
		MatchConfig.ai_riders,
		String(selected_level.get("name", "NEON GRID")),
		String(selected_level.get("status", "PREVIEW ONLY")),
		MatchConfig.match_duration
	]
	for count in _player_buttons.keys():
		var button: Button = _player_buttons[count]
		button.text = ("✓  " if count == MatchConfig.total_riders else "") + "%d RIDERS" % count
		button.modulate = Color.WHITE if count == MatchConfig.total_riders else Color(0.78, 0.84, 0.92, 1.0)


func _show_preview_notice() -> void:
	if not MatchConfig.is_configuration_valid():
		show_notice("CONFIGURATION NOT VALID", "Select a supported rider count and an available prototype mode.")
		return
	show_notice("MATCH CONFIGURATION SAVED", "Your match setup is valid and stored. The Phase 1 build does not contain a playable arena yet. Arena maps and actual riding begin in Phase 2.")
	AudioManager.play_confirm()
