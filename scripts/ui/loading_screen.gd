extends BaseScreen

signal resource_loaded(scene: PackedScene)
signal load_failed(reason: String)

const STATUS_MESSAGES: Array[String] = [
	"INITIALIZING SYSTEM",
	"CALIBRATING LIGHT CYCLES",
	"SYNCHRONIZING NEURAL GRID",
	"PREPARING CINEMATIC SCENE",
	"FINALIZING VISUAL SYSTEMS"
]

var _resource_path: String = ""
var _request_active: bool = false
var _progress_bar: ProgressBar
var _status_label: Label
var _percent_label: Label


func _ready() -> void:
	super._ready()
	var center := CenterContainer.new()
	center.set_anchors_and_offsets_preset(Control.PRESET_FULL_RECT)
	add_child(center)
	var column := VBoxContainer.new()
	column.custom_minimum_size = Vector2(520, 0)
	column.add_theme_constant_override("separation", 16)
	center.add_child(column)
	var brand := UIFactory.make_label("NEON CYCLE", 42, UIFactory.CYAN)
	brand.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
	column.add_child(brand)
	column.add_child(UIFactory.make_label("INITIALIZING RACE VISUALS", 13, UIFactory.MUTED))
	_status_label = UIFactory.make_label(STATUS_MESSAGES[0], 15, UIFactory.TEXT)
	_status_label.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
	column.add_child(_status_label)
	_progress_bar = ProgressBar.new()
	_progress_bar.custom_minimum_size = Vector2(480, 12)
	_progress_bar.max_value = 100.0
	_progress_bar.show_percentage = false
	column.add_child(_progress_bar)
	_percent_label = UIFactory.make_label("0%", 12, UIFactory.CYAN)
	_percent_label.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
	column.add_child(_percent_label)
	var footer := UIFactory.make_label("LOADING LOCAL CINEMATIC RESOURCES  /  NO NETWORK REQUIRED", 10, UIFactory.MUTED)
	footer.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
	column.add_child(footer)
	AudioManager.play_transition()


func begin_load(resource_path: String) -> void:
	_resource_path = resource_path
	var request_error: Error = ResourceLoader.load_threaded_request(_resource_path, "PackedScene", true)
	if request_error != OK:
		_request_active = false
		load_failed.emit("The cinematic scene could not be queued for loading. Error code: %d" % request_error)
		return
	_request_active = true
	set_process(true)


func _process(_delta: float) -> void:
	if not _request_active:
		return
	var progress: Array = []
	var status: ResourceLoader.ThreadLoadStatus = ResourceLoader.load_threaded_get_status(_resource_path, progress)
	var fraction: float = 0.0
	if not progress.is_empty():
		fraction = clampf(float(progress[0]), 0.0, 1.0)
	_progress_bar.value = fraction * 100.0
	_percent_label.text = "%d%%" % int(fraction * 100.0)
	var message_index: int = clampi(int(fraction * float(STATUS_MESSAGES.size())), 0, STATUS_MESSAGES.size() - 1)
	_status_label.text = STATUS_MESSAGES[message_index]

	if status == ResourceLoader.THREAD_LOAD_LOADED:
		_request_active = false
		set_process(false)
		var packed_scene := ResourceLoader.load_threaded_get(_resource_path) as PackedScene
		if packed_scene == null:
			load_failed.emit("The cinematic resource loaded, but it was not a valid PackedScene.")
		else:
			resource_loaded.emit(packed_scene)
	elif status == ResourceLoader.THREAD_LOAD_FAILED or status == ResourceLoader.THREAD_LOAD_INVALID_RESOURCE:
		_request_active = false
		set_process(false)
		load_failed.emit("Godot could not load the cinematic resource: " + _resource_path)
