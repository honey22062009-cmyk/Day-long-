extends BaseScreen

signal start_requested
signal skip_requested


func _ready() -> void:
	super._ready()
	var root := HBoxContainer.new()
	root.set_anchors_and_offsets_preset(Control.PRESET_FULL_RECT)
	root.add_theme_constant_override("separation", 0)
	add_child(root)

	var left := VBoxContainer.new()
	left.size_flags_horizontal = Control.SIZE_EXPAND_FILL
	left.alignment = BoxContainer.ALIGNMENT_CENTER
	left.add_theme_constant_override("separation", 14)
	left.add_theme_constant_override("margin_left", 76)
	left.add_theme_constant_override("margin_right", 36)
	root.add_child(left)

	var eyebrow := UIFactory.make_label("A NEW WORLD IS COMING ONLINE", 12, UIFactory.CYAN)
	left.add_child(eyebrow)
	var mark: Control = preload("res://scripts/ui/neon_logo_mark.gd").new() as Control
	mark.custom_minimum_size = Vector2(138, 116)
	left.add_child(mark)

	var logo := UIFactory.make_label("NEON\nCYCLE", 76, UIFactory.TEXT)
	logo.add_theme_font_size_override("font_size", 76)
	logo.add_theme_color_override("font_outline_color", Color("#163F53"))
	logo.add_theme_constant_override("outline_size", 1)
	logo.modulate.a = 0.0
	logo.scale = Vector2(0.96, 0.96)
	left.add_child(logo)

	var subtitle := UIFactory.make_label("RIDE THE LIGHT.\nOWN THE GRID.", 17, UIFactory.MUTED)
	left.add_child(subtitle)

	var divider := ColorRect.new()
	divider.color = Color("#2A5667")
	divider.custom_minimum_size = Vector2(210, 1)
	left.add_child(divider)

	var start_button := UIFactory.make_button("ENTER THE GRID     ↗", UIFactory.CYAN, Vector2(300, 64))
	start_button.alignment = HORIZONTAL_ALIGNMENT_LEFT
	start_button.pressed.connect(func() -> void:
		AudioManager.play_confirm()
		start_requested.emit()
	)
	left.add_child(start_button)

	var skip_button := UIFactory.make_button("SKIP INTRO", UIFactory.BLUE, Vector2(170, 42))
	skip_button.alignment = HORIZONTAL_ALIGNMENT_LEFT
	skip_button.add_theme_font_size_override("font_size", 12)
	skip_button.pressed.connect(func() -> void:
		AudioManager.play_ui_click()
		skip_requested.emit()
	)
	left.add_child(skip_button)

	var right := Control.new()
	right.size_flags_horizontal = Control.SIZE_EXPAND_FILL
	right.custom_minimum_size = Vector2(340, 0)
	root.add_child(right)
	var visual := _make_visual_panel()
	visual.set_anchors_and_offsets_preset(Control.PRESET_FULL_RECT)
	visual.offset_left = 0
	visual.offset_right = -58
	visual.offset_top = 92
	visual.offset_bottom = -92
	right.add_child(visual)

	var build := UIFactory.make_label("PRE-ALPHA  /  FOUNDATION BUILD  0.1.0", 10, UIFactory.MUTED)
	build.set_anchors_preset(Control.PRESET_BOTTOM_LEFT)
	build.position = Vector2(30, -28)
	add_child(build)

	var reveal := create_tween().set_parallel(true)
	reveal.tween_property(logo, "modulate:a", 1.0, 0.8)
	reveal.tween_property(logo, "scale", Vector2.ONE, 0.9).set_trans(Tween.TRANS_CUBIC).set_ease(Tween.EASE_OUT)
	reveal.tween_property(mark, "modulate:a", 1.0, 0.55).from(0.0)
	AudioManager.play_entry_chime()


func _make_visual_panel() -> Control:
	var panel := UIFactory.make_panel(Vector2.ZERO, UIFactory.CYAN)
	panel.modulate.a = 0.0
	var column := VBoxContainer.new()
	column.add_theme_constant_override("separation", 12)
	panel.add_child(column)
	column.add_child(UIFactory.make_section_title("SYSTEM STATUS"))
	column.add_child(UIFactory.make_label("LIGHT-CYCLE PROTOCOL", 22, UIFactory.TEXT))
	column.add_child(UIFactory.make_label("A prototype experience. The arena is still being built.", 12, UIFactory.MUTED))
	var spacer := Control.new()
	spacer.custom_minimum_size.y = 24
	column.add_child(spacer)
	for item in [
		["01", "VISUAL SYSTEM", "ONLINE"],
		["02", "RIDER SIMULATION", "IN DEVELOPMENT"],
		["03", "ARENA NETWORK", "OFFLINE"]
	]:
		var row := HBoxContainer.new()
		column.add_child(row)
		row.add_child(UIFactory.make_label(item[0], 12, UIFactory.CYAN))
		var name_label := UIFactory.make_label(item[1], 11, UIFactory.TEXT)
		name_label.size_flags_horizontal = Control.SIZE_EXPAND_FILL
		row.add_child(name_label)
		row.add_child(UIFactory.make_label(item[2], 9, UIFactory.MUTED))
	var bottom_space := Control.new()
	bottom_space.size_flags_vertical = Control.SIZE_EXPAND_FILL
	column.add_child(bottom_space)
	column.add_child(UIFactory.make_label("G H U M A R  /  N E O N  S E C T O R", 9, UIFactory.MUTED))
	return panel
