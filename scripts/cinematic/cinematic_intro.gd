extends Node3D

signal finished

const DURATION: float = 13.0
const BIKE_COLORS: Array[Color] = [
	Color("#00D9FF"),
	Color("#FF315A"),
	Color("#1677FF"),
	Color("#30FF9A"),
	Color("#7C8CFF"),
	Color("#FF8A3D")
]
const CAMERA_KEYS: Array[Dictionary] = [
	{"time": 0.0, "position": Vector3(0, 8, 32), "target": Vector3(0, 0, 0)},
	{"time": 2.0, "position": Vector3(0, 3.0, 18), "target": Vector3(0, 0.7, 0)},
	{"time": 4.1, "position": Vector3(-15, 4.0, 1), "target": Vector3(0, 0.8, -3)},
	{"time": 6.1, "position": Vector3(12, 2.8, 8), "target": Vector3(0, 0.8, -5)},
	{"time": 8.4, "position": Vector3(0, 12, 13), "target": Vector3(0, 0.5, 0)},
	{"time": 10.5, "position": Vector3(0, 6, 25), "target": Vector3(0, 1, -7)},
	{"time": 13.0, "position": Vector3(0, 5, 29), "target": Vector3(0, 1, -8)}
]

var _elapsed: float = 0.0
var _bikes: Array[Dictionary] = []
var _camera: Camera3D
var _title_label: Label
var _finished: bool = false


func _ready() -> void:
	_build_environment()
	_build_grid_environment()
	_build_camera()
	_build_bikes()
	_build_overlay()
	AudioManager.play_menu_ambience()
	AudioManager.play_cinematic_engine()
	set_process(true)


func _process(delta: float) -> void:
	if _finished:
		return
	_elapsed += delta
	_update_bikes()
	_update_camera()
	_update_title()
	if _elapsed >= DURATION:
		_finish_cinematic()


func _build_environment() -> void:
	var world := WorldEnvironment.new()
	var environment := Environment.new()
	environment.background_mode = Environment.BG_COLOR
	environment.background_color = Color("#030407")
	environment.ambient_light_source = Environment.AMBIENT_SOURCE_COLOR
	environment.ambient_light_color = Color("#122235")
	environment.ambient_light_energy = 0.34
	environment.fog_enabled = true
	environment.fog_light_color = Color("#07101B")
	environment.fog_density = 0.006
	environment.glow_enabled = bool(SettingsManager.get_setting("glow_enabled", true))
	environment.glow_intensity = 0.72
	environment.glow_strength = 0.88
	environment.glow_bloom = 0.08
	environment.tonemap_mode = Environment.TONE_MAPPER_FILMIC
	world.environment = environment
	add_child(world)

	var key_light := DirectionalLight3D.new()
	key_light.rotation_degrees = Vector3(-54, -28, 0)
	key_light.light_color = Color("#6688B8")
	key_light.light_energy = 0.22
	key_light.shadow_enabled = String(SettingsManager.get_setting("shadow_quality", "MEDIUM")) in ["MEDIUM", "HIGH"]
	add_child(key_light)


func _build_grid_environment() -> void:
	var ground := MeshInstance3D.new()
	var ground_mesh := PlaneMesh.new()
	ground_mesh.size = Vector2(100, 100)
	ground.mesh = ground_mesh
	ground.position.y = -0.08
	var ground_material := StandardMaterial3D.new()
	ground_material.albedo_color = Color("#050911")
	ground_material.metallic = 0.34
	ground_material.roughness = 0.42
	ground.material_override = ground_material
	add_child(ground)

	var grid_material := _make_emissive_material(Color("#0B4565"), 0.46)
	_add_grid_lines(76.0, grid_material)
	_add_edge_structures()
	_add_distant_particles()


func _add_grid_lines(span: float, material: Material) -> void:
	var count: int = 39
	var spacing: float = span / float(count - 1)
	var line_z_mesh := BoxMesh.new()
	line_z_mesh.size = Vector3(0.022, 0.012, span)
	var line_x_mesh := BoxMesh.new()
	line_x_mesh.size = Vector3(span, 0.012, 0.022)
	var z_lines := MultiMesh.new()
	z_lines.transform_format = MultiMesh.TRANSFORM_3D
	z_lines.mesh = line_z_mesh
	z_lines.instance_count = count
	for index in range(count):
		var x_value: float = -span * 0.5 + float(index) * spacing
		z_lines.set_instance_transform(index, Transform3D(Basis.IDENTITY, Vector3(x_value, -0.035, 0)))
	var z_instance := MultiMeshInstance3D.new()
	z_instance.multimesh = z_lines
	z_instance.material_override = material
	add_child(z_instance)

	var x_lines := MultiMesh.new()
	x_lines.transform_format = MultiMesh.TRANSFORM_3D
	x_lines.mesh = line_x_mesh
	x_lines.instance_count = count
	for index in range(count):
		var z_value: float = -span * 0.5 + float(index) * spacing
		x_lines.set_instance_transform(index, Transform3D(Basis.IDENTITY, Vector3(0, -0.034, z_value)))
	var x_instance := MultiMeshInstance3D.new()
	x_instance.multimesh = x_lines
	x_instance.material_override = material
	add_child(x_instance)


func _add_edge_structures() -> void:
	var quality: String = String(SettingsManager.get_setting("graphics_quality", "HIGH"))
	var structure_count: int = 8 if quality == "LOW" else (13 if quality == "MEDIUM" else 18)
	var pillar_material := _make_emissive_material(Color("#063A57"), 0.75)
	var pillar_mesh := BoxMesh.new()
	pillar_mesh.size = Vector3(0.22, 5.5, 0.28)
	for index in range(structure_count):
		var side: float = -1.0 if index % 2 == 0 else 1.0
		var z_value: float = -30.0 + float(index) * (60.0 / float(maxi(structure_count - 1, 1)))
		var pillar := MeshInstance3D.new()
		pillar.mesh = pillar_mesh
		pillar.material_override = pillar_material
		pillar.position = Vector3(side * 34.0, 2.7, z_value)
		add_child(pillar)


func _add_distant_particles() -> void:
	var quality: String = String(SettingsManager.get_setting("particle_quality", "MEDIUM"))
	var particle_count: int = 18 if quality == "LOW" else (42 if quality == "MEDIUM" else 68)
	if bool(SettingsManager.get_setting("reduced_effects", false)) or bool(SettingsManager.get_setting("battery_saver", false)):
		particle_count = mini(particle_count, 16)
	var particle_mesh := SphereMesh.new()
	particle_mesh.radius = 0.035
	particle_mesh.height = 0.07
	var particle_material := _make_emissive_material(Color("#2E94C8"), 1.1)
	var multimesh := MultiMesh.new()
	multimesh.transform_format = MultiMesh.TRANSFORM_3D
	multimesh.mesh = particle_mesh
	multimesh.instance_count = particle_count
	for index in range(particle_count):
		var x_value: float = randf_range(-31.0, 31.0)
		var y_value: float = randf_range(0.4, 8.0)
		var z_value: float = randf_range(-31.0, 31.0)
		var scale_value: float = randf_range(0.45, 1.25)
		multimesh.set_instance_transform(index, Transform3D(Basis.from_scale(Vector3.ONE * scale_value), Vector3(x_value, y_value, z_value)))
	var particles := MultiMeshInstance3D.new()
	particles.multimesh = multimesh
	particles.material_override = particle_material
	add_child(particles)


func _build_camera() -> void:
	_camera = Camera3D.new()
	_camera.current = true
	_camera.fov = 68.0
	add_child(_camera)
	_update_camera()


func _build_bikes() -> void:
	for index in range(14):
		var color_value: Color = BIKE_COLORS[index % BIKE_COLORS.size()]
		var root := Node3D.new()
		root.name = "CinematicLightCycle_%02d" % (index + 1)
		root.visible = false
		add_child(root)
		var wheels: Array[MeshInstance3D] = _build_bike_model(root, color_value, index)

		var trail_material := _make_emissive_material(color_value, 2.1)
		var trail_mesh := BoxMesh.new()
		trail_mesh.size = Vector3(0.055, 0.025, 1.0)
		var left_trail := MeshInstance3D.new()
		left_trail.mesh = trail_mesh
		left_trail.material_override = trail_material
		left_trail.visible = false
		add_child(left_trail)
		var right_trail := MeshInstance3D.new()
		right_trail.mesh = trail_mesh
		right_trail.material_override = trail_material
		right_trail.visible = false
		add_child(right_trail)

		var route_start: Vector3
		var route_end: Vector3
		match index % 3:
			0:
				route_start = Vector3(-38, 0.0, -17.0 + float(index) * 2.1)
				route_end = Vector3(38, 0.0, -17.0 + float(index) * 2.1)
			1:
				route_start = Vector3(38, 0.0, 16.0 - float(index) * 1.9)
				route_end = Vector3(-38, 0.0, 16.0 - float(index) * 1.9)
			_:
				route_start = Vector3(-15.0 + float(index) * 2.0, 0.0, 38)
				route_end = Vector3(-15.0 + float(index) * 2.0, 0.0, -38)
		_bikes.append({
			"root": root,
			"wheels": wheels,
			"left_trail": left_trail,
			"right_trail": right_trail,
			"start": route_start,
			"end": route_end,
			"delay": 0.45 + float(index) * 0.28,
			"duration": 6.2 + float(index % 4) * 0.32
		})


func _build_bike_model(root: Node3D, accent: Color, index: int) -> Array[MeshInstance3D]:
	var animated_wheels: Array[MeshInstance3D] = []
	var body_material := StandardMaterial3D.new()
	body_material.albedo_color = Color("#07101B")
	body_material.metallic = 0.82
	body_material.roughness = 0.24
	body_material.emission_enabled = true
	body_material.emission = accent.darkened(0.65)
	body_material.emission_energy_multiplier = 0.55
	_add_mesh(root, BoxMesh.new(), Vector3(0, 0.48, 0), body_material, Vector3(0.42, 0.24, 1.34))
	_add_mesh(root, BoxMesh.new(), Vector3(0, 0.63, -0.06), body_material, Vector3(0.29, 0.16, 0.62))
	_add_mesh(root, BoxMesh.new(), Vector3(0, 0.56, -0.54), _make_emissive_material(accent, 2.3), Vector3(0.34, 0.045, 0.07))
	_add_mesh(root, BoxMesh.new(), Vector3(0, 0.54, 0.63), _make_emissive_material(accent, 1.6), Vector3(0.30, 0.04, 0.055))

	var wheel_material := StandardMaterial3D.new()
	wheel_material.albedo_color = Color("#020407")
	wheel_material.metallic = 0.65
	wheel_material.roughness = 0.46
	for wheel_z in [-0.56, 0.56]:
		var wheel := MeshInstance3D.new()
		var wheel_mesh := CylinderMesh.new()
		wheel_mesh.top_radius = 0.29
		wheel_mesh.bottom_radius = 0.29
		wheel_mesh.height = 0.13
		wheel.mesh = wheel_mesh
		wheel.rotation.z = PI * 0.5
		wheel.position = Vector3(0, 0.34, wheel_z)
		wheel.material_override = wheel_material
		root.add_child(wheel)
		animated_wheels.append(wheel)
		var ring := MeshInstance3D.new()
		var ring_mesh := TorusMesh.new()
		ring_mesh.inner_radius = 0.255
		ring_mesh.outer_radius = 0.31
		ring.mesh = ring_mesh
		ring.rotation.y = PI * 0.5
		ring.position = Vector3(0, 0.34, wheel_z)
		ring.material_override = _make_emissive_material(accent, 2.0)
		root.add_child(ring)

	# Add a rider silhouette and sculpted fairing details so the cycles read as vehicles,
	# not moving rectangular blocks.
	var rider_material := StandardMaterial3D.new()
	rider_material.albedo_color = Color("#03070D")
	rider_material.metallic = 0.58
	rider_material.roughness = 0.32
	var torso_mesh := CapsuleMesh.new()
	torso_mesh.radius = 0.13
	torso_mesh.height = 0.48
	var torso := MeshInstance3D.new()
	torso.mesh = torso_mesh
	torso.position = Vector3(0, 0.82, 0.08)
	torso.rotation.x = -0.30
	torso.material_override = rider_material
	root.add_child(torso)
	var helmet_mesh := SphereMesh.new()
	helmet_mesh.radius = 0.145
	helmet_mesh.height = 0.29
	var helmet := MeshInstance3D.new()
	helmet.mesh = helmet_mesh
	helmet.position = Vector3(0, 1.08, -0.10)
	helmet.material_override = rider_material
	root.add_child(helmet)
	_add_mesh(root, BoxMesh.new(), Vector3(-0.27, 0.50, 0.02), _make_emissive_material(accent, 1.25), Vector3(0.12, 0.12, 0.72))
	_add_mesh(root, BoxMesh.new(), Vector3(0.27, 0.50, 0.02), _make_emissive_material(accent, 1.25), Vector3(0.12, 0.12, 0.72))
	_add_mesh(root, BoxMesh.new(), Vector3(0, 0.70, -0.45), _make_emissive_material(accent.lightened(0.25), 2.8), Vector3(0.25, 0.035, 0.035))

	if index < 6:
		var head_glow := OmniLight3D.new()
		head_glow.position = Vector3(0, 0.62, -0.85)
		head_glow.light_color = accent
		head_glow.light_energy = 0.48
		head_glow.omni_range = 3.8
		head_glow.shadow_enabled = false
		root.add_child(head_glow)
	return animated_wheels


func _add_mesh(parent: Node3D, mesh_resource: Mesh, local_position: Vector3, material: Material, dimensions: Vector3) -> void:
	var instance := MeshInstance3D.new()
	instance.mesh = mesh_resource
	if instance.mesh is BoxMesh:
		(instance.mesh as BoxMesh).size = dimensions
	instance.material_override = material
	instance.position = local_position
	parent.add_child(instance)


func _make_emissive_material(color_value: Color, energy: float) -> StandardMaterial3D:
	var material := StandardMaterial3D.new()
	material.shading_mode = BaseMaterial3D.SHADING_MODE_UNSHADED
	material.albedo_color = color_value
	material.emission_enabled = true
	material.emission = color_value
	material.emission_energy_multiplier = energy
	return material


func _update_bikes() -> void:
	for bike in _bikes:
		var root: Node3D = bike["root"]
		var left_trail: MeshInstance3D = bike["left_trail"]
		var right_trail: MeshInstance3D = bike["right_trail"]
		var delay: float = float(bike["delay"])
		if _elapsed < delay:
			root.visible = false
			left_trail.visible = false
			right_trail.visible = false
			continue
		var duration: float = float(bike["duration"])
		var raw_progress: float = (_elapsed - delay) / duration
		var progress: float = clampf(raw_progress, 0.0, 1.0)
		var travel: float = 1.0 - pow(1.0 - progress, 2.15)
		var start: Vector3 = bike["start"]
		var finish: Vector3 = bike["end"]
		var direction: Vector3 = (finish - start).normalized()
		var position_value: Vector3 = start.lerp(finish, travel)
		position_value.y = 0.02 + sin((_elapsed - delay) * 8.5) * 0.018
		root.position = position_value
		root.visible = raw_progress < 1.0
		var entrance_scale: float = clampf(raw_progress * 7.0, 0.0, 1.0)
		root.scale = Vector3.ONE * entrance_scale
		root.look_at(root.position + direction, Vector3.UP)
		root.rotation.z = sin((_elapsed - delay) * 5.2) * 0.025
		var wheels: Array = bike["wheels"]
		for wheel in wheels:
			(wheel as MeshInstance3D).rotate_object_local(Vector3.RIGHT, 9.5 * get_process_delta_time())

		var trail_length: float = maxf(start.distance_to(root.position), 0.35)
		var trail_center: Vector3 = start.lerp(root.position, 0.5)
		trail_center.y = 0.075
		var side: Vector3 = direction.cross(Vector3.UP).normalized()
		left_trail.visible = progress > 0.025
		right_trail.visible = progress > 0.025
		left_trail.scale = Vector3(1.0, 1.0, trail_length)
		right_trail.scale = Vector3(1.0, 1.0, trail_length)
		left_trail.position = trail_center - side * 0.16
		right_trail.position = trail_center + side * 0.16
		left_trail.look_at(trail_center - direction, Vector3.UP)
		right_trail.look_at(trail_center - direction, Vector3.UP)


func _update_camera() -> void:
	if _camera == null:
		return
	if bool(SettingsManager.get_setting("reduce_motion", false)):
		_camera.position = Vector3(0, 11, 26)
		_camera.look_at(Vector3(0, 0.5, 0), Vector3.UP)
		return
	var next_index: int = CAMERA_KEYS.size() - 1
	for index in range(1, CAMERA_KEYS.size()):
		if _elapsed <= float(CAMERA_KEYS[index]["time"]):
			next_index = index
			break
	var first: Dictionary = CAMERA_KEYS[maxi(next_index - 1, 0)]
	var second: Dictionary = CAMERA_KEYS[next_index]
	var start_time: float = float(first["time"])
	var end_time: float = float(second["time"])
	var blend: float = clampf((_elapsed - start_time) / maxf(end_time - start_time, 0.001), 0.0, 1.0)
	blend = blend * blend * (3.0 - 2.0 * blend)
	var first_position: Vector3 = first["position"]
	var second_position: Vector3 = second["position"]
	var first_target: Vector3 = first["target"]
	var second_target: Vector3 = second["target"]
	_camera.position = first_position.lerp(second_position, blend)
	_camera.position.x += sin(_elapsed * 0.42) * 0.34
	_camera.position.y += sin(_elapsed * 0.73) * 0.12
	_camera.fov = 67.0 + sin(_elapsed * 0.38) * 2.0
	_camera.look_at(first_target.lerp(second_target, blend), Vector3.UP)


func _build_overlay() -> void:
	var layer := CanvasLayer.new()
	layer.layer = 5
	add_child(layer)
	var overlay := Control.new()
	overlay.set_anchors_and_offsets_preset(Control.PRESET_FULL_RECT)
	layer.add_child(overlay)
	var center := CenterContainer.new()
	center.set_anchors_and_offsets_preset(Control.PRESET_FULL_RECT)
	overlay.add_child(center)
	var title_column := VBoxContainer.new()
	title_column.add_theme_constant_override("separation", 5)
	title_column.alignment = BoxContainer.ALIGNMENT_CENTER
	center.add_child(title_column)
	_title_label = Label.new()
	_title_label.text = "NEON CYCLE"
	_title_label.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
	_title_label.add_theme_font_size_override("font_size", 66)
	_title_label.add_theme_color_override("font_color", Color("#F4F7FF"))
	_title_label.add_theme_color_override("font_outline_color", Color("#00D9FF"))
	_title_label.add_theme_constant_override("outline_size", 2)
	_title_label.modulate.a = 0.0
	title_column.add_child(_title_label)
	var subtitle := Label.new()
	subtitle.text = "RIDE THE LIGHT. OWN THE GRID."
	subtitle.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
	subtitle.add_theme_font_size_override("font_size", 13)
	subtitle.add_theme_color_override("font_color", Color("#00D9FF"))
	title_column.add_child(subtitle)
	var skip := UIFactory.make_button("SKIP", UIFactory.BLUE, Vector2(105, 40))
	skip.set_anchors_preset(Control.PRESET_TOP_RIGHT)
	skip.position = Vector2(-132, 24)
	skip.add_theme_font_size_override("font_size", 12)
	skip.pressed.connect(_finish_cinematic)
	overlay.add_child(skip)


func _update_title() -> void:
	if _title_label == null:
		return
	var fade_start: float = 10.35
	var fade_duration: float = 1.55
	var alpha: float = clampf((_elapsed - fade_start) / fade_duration, 0.0, 1.0)
	if bool(SettingsManager.get_setting("reduce_flashing", true)):
		_title_label.modulate.a = alpha
	else:
		_title_label.modulate.a = alpha * (0.94 + 0.06 * sin(_elapsed * 7.0))


func _finish_cinematic() -> void:
	if _finished:
		return
	_finished = true
	set_process(false)
	finished.emit()
