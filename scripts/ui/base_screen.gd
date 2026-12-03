class_name BaseScreen
extends Control

signal back_requested


func _ready() -> void:
	set_anchors_and_offsets_preset(Control.PRESET_FULL_RECT)
	mouse_filter = Control.MOUSE_FILTER_STOP
	theme = UIFactory.make_theme()
	var backdrop: Control = preload("res://scripts/ui/neon_backdrop.gd").new() as Control
	backdrop.set_anchors_and_offsets_preset(Control.PRESET_FULL_RECT)
	backdrop.z_index = -10
	add_child(backdrop)


func create_page_layout() -> VBoxContainer:
	var margin := MarginContainer.new()
	margin.set_anchors_and_offsets_preset(Control.PRESET_FULL_RECT)
	margin.add_theme_constant_override("margin_left", 38)
	margin.add_theme_constant_override("margin_right", 38)
	margin.add_theme_constant_override("margin_top", 26)
	margin.add_theme_constant_override("margin_bottom", 28)
	add_child(margin)
	var content := VBoxContainer.new()
	content.add_theme_constant_override("separation", 15)
	margin.add_child(content)
	return content


func add_header(parent: VBoxContainer, title_text: String, subtitle_text: String = "") -> void:
	var header := HBoxContainer.new()
	header.add_theme_constant_override("separation", 18)
	parent.add_child(header)
	var back := UIFactory.make_button("‹  BACK", UIFactory.BLUE, Vector2(128, 46))
	back.pressed.connect(func() -> void:
		AudioManager.play_ui_click()
		back_requested.emit()
	)
	header.add_child(back)
	var title_column := VBoxContainer.new()
	title_column.add_theme_constant_override("separation", 2)
	title_column.size_flags_horizontal = Control.SIZE_EXPAND_FILL
	header.add_child(title_column)
	var title_label := UIFactory.make_label(title_text, 27, UIFactory.TEXT)
	title_column.add_child(title_label)
	if not subtitle_text.is_empty():
		title_column.add_child(UIFactory.make_label(subtitle_text, 12, UIFactory.MUTED))
	var brand := UIFactory.make_label("NEON CYCLE  /  0.1.0", 12, UIFactory.CYAN)
	brand.horizontal_alignment = HORIZONTAL_ALIGNMENT_RIGHT
	header.add_child(brand)


func make_card_body(panel: PanelContainer, gap: int = 12) -> VBoxContainer:
	var column := VBoxContainer.new()
	column.add_theme_constant_override("separation", gap)
	panel.add_child(column)
	return column


func show_notice(title_text: String, body_text: String) -> void:
	var dialog := AcceptDialog.new()
	dialog.title = title_text
	dialog.dialog_text = body_text
	dialog.ok_button_text = "UNDERSTOOD"
	add_child(dialog)
	dialog.confirmed.connect(func() -> void:
		dialog.queue_free()
	)
	dialog.popup_centered(Vector2i(480, 220))
	AudioManager.play_transition()
