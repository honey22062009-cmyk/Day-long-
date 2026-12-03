extends BaseScreen

signal continue_requested

var _selected_label: Label
var _level_buttons: Dictionary = {}


func _ready() -> void:
	super._ready()
	var page := create_page_layout()
	add_header(page, "LEVEL SELECT", "PROTOTYPE ENTRIES  /  PLAYABLE ARENAS ARRIVE IN PHASE 2")
	var selected_row := HBoxContainer.new()
	page.add_child(selected_row)
	selected_row.add_child(UIFactory.make_section_title("CURRENT SELECTION"))
	_selected_label = UIFactory.make_label("", 15, UIFactory.CYAN)
	_selected_label.size_flags_horizontal = Control.SIZE_EXPAND_FILL
	selected_row.add_child(_selected_label)

	var scroll := ScrollContainer.new()
	scroll.size_flags_vertical = Control.SIZE_EXPAND_FILL
	page.add_child(scroll)
	var grid := GridContainer.new()
	grid.columns = 2
	grid.size_flags_horizontal = Control.SIZE_EXPAND_FILL
	grid.add_theme_constant_override("h_separation", 14)
	grid.add_theme_constant_override("v_separation", 14)
	scroll.add_child(grid)

	for level in LevelCatalog.get_levels():
		var level_id: String = String(level.get("id", ""))
		var panel := UIFactory.make_panel(Vector2(0, 150), UIFactory.BLUE)
		panel.size_flags_horizontal = Control.SIZE_EXPAND_FILL
		grid.add_child(panel)
		var content := make_card_body(panel, 8)
		var title := UIFactory.make_label(String(level.get("name", "UNKNOWN")), 20, UIFactory.TEXT)
		content.add_child(title)
		content.add_child(UIFactory.make_label(String(level.get("description", "")), 12, UIFactory.MUTED))
		var state_text: String = String(level.get("status", "UPCOMING"))
		content.add_child(UIFactory.make_label(state_text + "  /  NO PLAYABLE SCENE", 10, UIFactory.CYAN))
		var select_button := UIFactory.make_button("SELECT LEVEL", UIFactory.BLUE, Vector2(0, 42))
		select_button.size_flags_horizontal = Control.SIZE_EXPAND_FILL
		select_button.pressed.connect(_select_level.bind(level_id))
		content.add_child(select_button)
		_level_buttons[level_id] = select_button

	var footer := HBoxContainer.new()
	page.add_child(footer)
	var note := UIFactory.make_label("Selections are saved for the next development phase. No arena is loaded from this screen.", 11, UIFactory.MUTED)
	note.size_flags_horizontal = Control.SIZE_EXPAND_FILL
	footer.add_child(note)
	var proceed := UIFactory.make_button("CONFIRM SELECTION", UIFactory.CYAN, Vector2(250, 50))
	proceed.pressed.connect(func() -> void:
		AudioManager.play_confirm()
		continue_requested.emit()
	)
	footer.add_child(proceed)
	_refresh()


func _select_level(level_id: String) -> void:
	if MatchConfig.set_level(level_id):
		AudioManager.play_confirm()
		_refresh()


func _refresh() -> void:
	var selected: Dictionary = LevelCatalog.get_level(MatchConfig.selected_level_id)
	_selected_label.text = String(selected.get("name", "NEON GRID")) + "  /  " + String(selected.get("status", "PREVIEW ONLY"))
	for level_id in _level_buttons.keys():
		var button: Button = _level_buttons[level_id]
		button.text = "✓  SELECTED" if level_id == MatchConfig.selected_level_id else "SELECT LEVEL"
		button.modulate = Color.WHITE if level_id == MatchConfig.selected_level_id else Color(0.78, 0.84, 0.92, 1.0)
