extends Control

var _time: float = 0.0
var _particles: Array[Vector2] = []


func _ready() -> void:
	mouse_filter = Control.MOUSE_FILTER_IGNORE
	for index in range(42):
		_particles.append(Vector2(randf(), randf()))


func _process(delta: float) -> void:
	if not bool(SettingsManager.get_setting("reduce_motion", false)):
		_time += delta
		queue_redraw()


func _draw() -> void:
	var bounds: Vector2 = size
	draw_rect(Rect2(Vector2.ZERO, bounds), Color("#030407"), true)
	var accent: Color = Color("#00D9FF")
	if bool(SettingsManager.get_setting("high_contrast", false)):
		accent = Color("#48E8FF")
	var motion_factor: float = 0.35 if bool(SettingsManager.get_setting("reduce_motion", false)) else 1.0
	var drift: float = fposmod(_time * 10.0 * motion_factor, 64.0)
	for line_index in range(-1, 22):
		var x: float = float(line_index) * 64.0 + drift
		draw_line(Vector2(x, 0), Vector2(x - 150, bounds.y), Color(accent.r, accent.g, accent.b, 0.045), 1.0)
	for row_index in range(9):
		var y: float = bounds.y * float(row_index) / 8.0
		draw_line(Vector2(0, y), Vector2(bounds.x, y), Color("#1C2A3C"), 1.0)
	for particle in _particles:
		var p := Vector2(fposmod(particle.x * bounds.x + _time * 5.0 * motion_factor, maxf(bounds.x, 1.0)), particle.y * bounds.y)
		draw_circle(p, 1.2, Color(accent.r, accent.g, accent.b, 0.22))
	var band_y: float = bounds.y * 0.78 + sin(_time * 0.35) * 8.0 * motion_factor
	draw_line(Vector2(0, band_y), Vector2(bounds.x, band_y), Color("#1677FF"), 1.0)
