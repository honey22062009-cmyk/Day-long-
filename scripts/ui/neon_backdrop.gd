extends Control

var _time: float = 0.0
var _particles: Array[Vector2] = []


func _ready() -> void:
	mouse_filter = Control.MOUSE_FILTER_IGNORE
	for index in range(58):
		_particles.append(Vector2(randf(), randf()))


func _process(delta: float) -> void:
	if not bool(SettingsManager.get_setting("reduce_motion", false)):
		_time += delta
		queue_redraw()


func _draw() -> void:
	var bounds: Vector2 = size
	draw_rect(Rect2(Vector2.ZERO, bounds), Color("#05070D"), true)
	var accent := Color("#42DDF5")
	if bool(SettingsManager.get_setting("high_contrast", false)):
		accent = Color("#78F0FF")
	var motion_factor := 0.28 if bool(SettingsManager.get_setting("reduce_motion", false)) else 1.0

	# Subtle atmospheric pools, rather than a screen full of distracting grid lines.
	draw_circle(Vector2(bounds.x * 0.78, bounds.y * 0.18), minf(bounds.x, bounds.y) * 0.42, Color(0.02, 0.18, 0.25, 0.12))
	draw_circle(Vector2(bounds.x * 0.12, bounds.y * 0.88), minf(bounds.x, bounds.y) * 0.34, Color(0.08, 0.10, 0.28, 0.12))

	var grid_spacing := 72.0
	var drift := fposmod(_time * 5.0 * motion_factor, grid_spacing)
	for index in range(-1, int(bounds.x / grid_spacing) + 2):
		var x := float(index) * grid_spacing + drift
		draw_line(Vector2(x, 0), Vector2(x, bounds.y), Color(accent.r, accent.g, accent.b, 0.035), 1.0)
	for index in range(0, int(bounds.y / grid_spacing) + 2):
		var y := float(index) * grid_spacing
		draw_line(Vector2(0, y), Vector2(bounds.x, y), Color(accent.r, accent.g, accent.b, 0.025), 1.0)

	for index in range(_particles.size()):
		var particle: Vector2 = _particles[index]
		var p := Vector2(fposmod(particle.x * bounds.x + _time * (7.0 + float(index % 4)) * motion_factor, maxf(bounds.x, 1.0)), fposmod(particle.y * bounds.y + _time * 2.0 * motion_factor, maxf(bounds.y, 1.0)))
		draw_circle(p, 1.0 if index % 3 else 1.7, Color(accent.r, accent.g, accent.b, 0.16))

	# Restrained corner brackets give the screen a deliberate HUD frame.
	var inset := 22.0
	var arm := 34.0
	var corner_color := Color(accent.r, accent.g, accent.b, 0.28)
	for corner in [Vector2(inset, inset), Vector2(bounds.x - inset, inset), Vector2(inset, bounds.y - inset), Vector2(bounds.x - inset, bounds.y - inset)]:
		var sx := 1.0 if corner.x < bounds.x * 0.5 else -1.0
		var sy := 1.0 if corner.y < bounds.y * 0.5 else -1.0
		draw_line(corner, corner + Vector2(arm * sx, 0), corner_color, 2.0)
		draw_line(corner, corner + Vector2(0, arm * sy), corner_color, 2.0)
