class_name UIFactory
extends RefCounted

const BG: Color = Color("#030407")
const PANEL: Color = Color("#080B12")
const CYAN: Color = Color("#00D9FF")
const BLUE: Color = Color("#1677FF")
const RED: Color = Color("#FF315A")
const GREEN: Color = Color("#30FF9A")
const TEXT: Color = Color("#F4F7FF")
const MUTED: Color = Color("#8993A5")


static func _ui_scale() -> float:
	return clampf(float(SettingsManager.get_setting("ui_scale", 1.0)), 0.85, 1.15)


static func make_label(value: String, font_size: int = 18, color_value: Color = TEXT) -> Label:
	var label := Label.new()
	label.text = value
	label.add_theme_font_size_override("font_size", roundi(float(font_size) * _ui_scale()))
	label.add_theme_color_override("font_color", color_value)
	label.autowrap_mode = TextServer.AUTOWRAP_WORD_SMART
	return label


static func make_button(value: String, accent: Color = CYAN, minimum: Vector2 = Vector2(240, 54)) -> Button:
	var button := Button.new()
	button.text = value
	button.custom_minimum_size = minimum * _ui_scale()
	button.focus_mode = Control.FOCUS_ALL
	button.mouse_default_cursor_shape = Control.CURSOR_POINTING_HAND
	button.add_theme_font_size_override("font_size", roundi(17.0 * _ui_scale()))
	button.add_theme_color_override("font_color", TEXT)
	button.add_theme_color_override("font_hover_color", Color.WHITE)
	button.add_theme_color_override("font_pressed_color", Color.WHITE)
	button.add_theme_color_override("font_disabled_color", Color("#4B5360"))
	button.add_theme_stylebox_override("normal", _button_style(Color("#080D16"), accent.darkened(0.55), 1))
	button.add_theme_stylebox_override("hover", _button_style(Color("#0B1B26"), accent, 2))
	button.add_theme_stylebox_override("pressed", _button_style(Color("#102B38"), accent.lightened(0.15), 2))
	button.add_theme_stylebox_override("disabled", _button_style(Color("#080A0F"), Color("#242B36"), 1))
	button.add_theme_stylebox_override("focus", _button_style(Color("#0B1B26"), accent, 2))
	return button


static func make_panel(minimum: Vector2 = Vector2.ZERO, accent: Color = CYAN) -> PanelContainer:
	var panel := PanelContainer.new()
	panel.custom_minimum_size = minimum
	var style := StyleBoxFlat.new()
	style.bg_color = PANEL
	style.border_color = Color(accent.r, accent.g, accent.b, 0.30)
	style.set_border_width_all(1)
	style.set_corner_radius_all(7)
	style.content_margin_left = 18
	style.content_margin_right = 18
	style.content_margin_top = 16
	style.content_margin_bottom = 16
	panel.add_theme_stylebox_override("panel", style)
	return panel


static func make_section_title(value: String, accent: Color = CYAN) -> Label:
	return make_label(value, 15, accent)


static func make_theme() -> Theme:
	var theme := Theme.new()
	theme.default_font_size = roundi(16.0 * _ui_scale())
	theme.set_color("font_color", "Label", TEXT)
	theme.set_color("font_color", "Button", TEXT)
	theme.set_color("font_hover_color", "Button", Color.WHITE)
	theme.set_color("font_disabled_color", "Button", Color("#4B5360"))
	return theme


static func _button_style(background: Color, border: Color, border_size: int) -> StyleBoxFlat:
	var style := StyleBoxFlat.new()
	style.bg_color = background
	style.border_color = border
	style.set_border_width_all(border_size)
	style.set_corner_radius_all(5)
	style.content_margin_left = 18
	style.content_margin_right = 18
	style.content_margin_top = 12
	style.content_margin_bottom = 12
	return style
