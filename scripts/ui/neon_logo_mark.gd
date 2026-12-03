extends Control

var _reveal: float = 0.0
var _elapsed: float = 0.0


func _ready() -> void:
	custom_minimum_size = Vector2(118, 102)
	size = custom_minimum_size
	mouse_filter = Control.MOUSE_FILTER_IGNORE
	set_process(true)


func _process(delta: float) -> void:
	_elapsed += delta
	if bool(SettingsManager.get_setting("reduce_motion", false)):
		_reveal = 1.0
	else:
		_reveal = minf(_reveal + delta * 0.9, 1.0)
	queue_redraw()


func _draw() -> void:
	var center := size * 0.5
	var outer := PackedVector2Array([
		center + Vector2(0, -42),
		center + Vector2(36, -20),
		center + Vector2(36, 20),
		center + Vector2(0, 42),
		center + Vector2(-36, 20),
		center + Vector2(-36, -20),
		center + Vector2(0, -42)
	])
	var segment_count: int = outer.size() - 1
	var segments_to_draw: float = float(segment_count) * _reveal
	for index in range(segment_count):
		if float(index) >= segments_to_draw:
			break
		var segment_fraction: float = minf(segments_to_draw - float(index), 1.0)
		var start_point: Vector2 = outer[index]
		var end_point: Vector2 = outer[index].lerp(outer[index + 1], segment_fraction)
		draw_line(start_point, end_point, Color("#00D9FF"), 3.0, true)
	var inner_path := PackedVector2Array([
		center + Vector2(-15, 16),
		center + Vector2(-15, -16),
		center + Vector2(15, 16),
		center + Vector2(15, -16)
	])
	var inner_progress: float = clampf((_reveal - 0.25) / 0.75, 0.0, 1.0)
	if inner_progress > 0.0:
		var full_length: float = inner_path[0].distance_to(inner_path[1]) + inner_path[1].distance_to(inner_path[2]) + inner_path[2].distance_to(inner_path[3])
		var remaining: float = full_length * inner_progress
		for index in range(inner_path.size() - 1):
			var segment_length: float = inner_path[index].distance_to(inner_path[index + 1])
			var portion: float = minf(remaining, segment_length)
			if portion > 0.0:
				draw_line(inner_path[index], inner_path[index].lerp(inner_path[index + 1], portion / segment_length), Color("#F4F7FF"), 2.0, true)
			remaining -= portion
			if remaining <= 0.0:
				break
	if not bool(SettingsManager.get_setting("reduce_flashing", true)):
		var pulse: float = 0.72 + 0.28 * sin(_elapsed * 3.0)
		draw_circle(center, 3.0, Color(0.0, 0.85, 1.0, pulse))
	else:
		draw_circle(center, 2.2, Color("#00D9FF"))
