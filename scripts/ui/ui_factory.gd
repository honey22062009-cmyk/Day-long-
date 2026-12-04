class_name UIFactory
extends RefCounted

const BG: Color = Color("#05070D")
const PANEL: Color = Color("#0B111B")
const CYAN: Color = Color("#52E7FF")
const BLUE: Color = Color("#647BFF")
const RED: Color = Color("#FF5577")
const GREEN: Color = Color("#48E5AE")
const TEXT: Color = Color("#F4F7FC")
const MUTED: Color = Color("#8D9AAA")


static func _ui_scale() -> float:
	return clampf(float(SettingsManager.get_setting("ui_scale", 1.0)), 0.85, 1.15)


static func make_label(value: String, font_size: int = 18, color_value: Color = TEXT) -> Label:
	var label := Label.new()
	label.text = value
	label.add_theme_font_size_override("font_size", roundi(float(font_size) * _ui_scale()))
	label.add_theme_color_override("font_color", color_value)
	label.add_theme_color_override("font_shadow_color", Color(0.0, 0.0, 0.0, 0.42))
	label.add_theme_constant_override("shadow_offset_x", 0)
	label.add_theme_constant_override("shadow_offset_y", 2)
	label.autowrap_mode = TextServer.AUTOWRAP_WORD_SMART
	return label


static func make_button(value: String, accent: Color = CYAN, minimum: Vector2 = Vector2(240, 54)) -> Button:
	var button := Button.new()
	button.text = value
	button.custom_minimum_size = minimum * _ui_scale()
	button.focus_mode = Control.FOCUS_ALL
	button.mouse_default_cursor_shape = Control.CURSOR_POINTING_HAND
	button.add_theme_font_size_override("font_size", roundi(16.0 * _ui_scale()))
	button.add_theme_color_override("font_color", TEXT)
	button.add_theme_color_override("font_hover_color", Color.WHITE)
	button.add_theme_color_override("font_pressed_color", Color.WHITE)
	button.add_theme_color_override("font_disabled_color", Color("#586474"))
	button.add_theme_stylebox_override("normal", _button_style(Color("#0B121D"), Color("#253548"), 1, 10))
	button.add_theme_stylebox_override("hover", _button_style(Color("#102333"), accent, 1, 10, 12))
	button.add_theme_stylebox_override("pressed", _button_style(Color("#153246"), accent.lightened(0.12), 2, 10, 7))
	button.add_theme_stylebox_override("disabled", _button_style(Color("#090D14"), Color("#202A36"), 1, 10))
	button.add_theme_stylebox_override("focus", _button_style(Color("#102333"), accent, 2, 10, 12))
	return button


static func make_panel(minimum: Vector2 = Vector2.ZERO, accent: Color = CYAN) -> PanelContainer:
	var panel := PanelContainer.new()
	panel.custom_minimum_size = minimum
	var style := StyleBoxFlat.new()
	style.bg_color = PANEL
	style.border_color = Color(accent.r, accent.g, accent.b, 0.22)
	style.set_border_width_all(1)
	style.set_corner_radius_all(14)
	style.shadow_color = Color(0.0, 0.0, 0.0, 0.34)
	style.shadow_size = 14
	style.shadow_offset = Vector2(0, 6)
	style.content_margin_left = 22
	style.content_margin_right = 22
	style.content_margin_top = 20
	style.content_margin_bottom = 20
	panel.add_theme_stylebox_override("panel", style)
	return panel


static func make_section_title(value: String, accent: Color = CYAN) -> Label:
	return make_label(value, 13, accent)


static func make_theme() -> Theme:
	var theme := Theme.new()
	theme.default_font_size = roundi(16.0 * _ui_scale())
	theme.set_color("font_color", "Label", TEXT)
	theme.set_color("font_color", "Button", TEXT)
	theme.set_color("font_hover_color", "Button", Color.WHITE)
	theme.set_color("font_disabled_color", "Button", Color("#586474"))
	return theme


static func _button_style(background: Color, border: Color, border_size: int, radius: int = 10, glow: int = 0) -> StyleBoxFlat:
	var style := StyleBoxFlat.new()
	style.bg_color = background
	style.border_color = border
	style.set_border_width_all(border_size)
	style.set_corner_radius_all(radius)
	style.shadow_color = Color(border.r, border.g, border.b, 0.18 if glow > 0 else 0.0)
	style.shadow_size = glow
	style.shadow_offset = Vector2.ZERO
	style.content_margin_left = 22
	style.content_margin_right = 22
	style.content_margin_top = 13
	style.content_margin_bottom = 13
	return style
