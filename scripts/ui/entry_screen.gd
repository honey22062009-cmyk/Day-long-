extends BaseScreen

signal start_requested
signal skip_requested


func _ready() -> void:
	super._ready()
	var center := CenterContainer.new()
	center.set_anchors_and_offsets_preset(Control.PRESET_FULL_RECT)
	add_child(center)
	var column := VBoxContainer.new()
	column.custom_minimum_size = Vector2(520, 0)
	column.alignment = BoxContainer.ALIGNMENT_CENTER
	column.add_theme_constant_override("separation", 15)
	center.add_child(column)

	var eyebrow := UIFactory.make_label("SYSTEM ONLINE  /  LIGHT-CYCLE PROGRAM", 13, UIFactory.CYAN)
	eyebrow.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
	column.add_child(eyebrow)

	var mark: Control = preload("res://scripts/ui/neon_logo_mark.gd").new() as Control
	mark.size_flags_horizontal = Control.SIZE_SHRINK_CENTER
	column.add_child(mark)

	var logo := UIFactory.make_label("NEON CYCLE", 68, UIFactory.TEXT)
	logo.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
	logo.add_theme_color_override("font_outline_color", Color("#00D9FF"))
	logo.add_theme_constant_override("outline_size", 1)
	logo.modulate.a = 0.0
	logo.scale = Vector2(0.94, 0.94)
	column.add_child(logo)

	var subtitle := UIFactory.make_label("RIDE THE LIGHT. OWN THE GRID.", 15, UIFactory.MUTED)
	subtitle.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
	column.add_child(subtitle)

	var accent := ColorRect.new()
	accent.custom_minimum_size = Vector2(4, 2)
	accent.color = UIFactory.CYAN
	accent.size_flags_horizontal = Control.SIZE_SHRINK_CENTER
	column.add_child(accent)

	var start_button := UIFactory.make_button("START", UIFactory.CYAN, Vector2(300, 66))
	start_button.pressed.connect(func() -> void:
		AudioManager.play_confirm()
		start_requested.emit()
	)
	column.add_child(start_button)

	var skip_button := UIFactory.make_button("SKIP TO MAIN MENU", UIFactory.BLUE, Vector2(220, 42))
	skip_button.add_theme_font_size_override("font_size", 13)
	skip_button.pressed.connect(func() -> void:
		AudioManager.play_ui_click()
		skip_requested.emit()
	)
	column.add_child(skip_button)

	var version := UIFactory.make_label("BUILD 0.1.0  •  PHASE 01 FOUNDATION", 11, UIFactory.MUTED)
	version.set_anchors_and_offsets_preset(Control.PRESET_BOTTOM_LEFT)
	version.position = Vector2(30, -34)
	add_child(version)

	var tween := create_tween().set_parallel(true)
	tween.tween_property(logo, "modulate:a", 1.0, 1.05)
	tween.tween_property(logo, "scale", Vector2.ONE, 1.0).set_trans(Tween.TRANS_BACK).set_ease(Tween.EASE_OUT)
	var line_tween := create_tween()
	line_tween.tween_property(accent, "custom_minimum_size:x", 160.0, 0.7).set_trans(Tween.TRANS_CUBIC).set_ease(Tween.EASE_OUT)
	AudioManager.play_entry_chime()
