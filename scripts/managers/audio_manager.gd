extends Node

const MIX_RATE: float = 22050.0
const BUS_NAMES: Array[String] = ["Music", "SFX", "UI"]

var _music_player: AudioStreamPlayer
var _music_phase_a: float = 0.0
var _music_phase_b: float = 0.0
var _music_enabled: bool = false
var _muted: bool = false


func _ready() -> void:
	_ensure_buses()
	_create_music_player()


func _process(_delta: float) -> void:
	if not _music_enabled or not is_instance_valid(_music_player) or not _music_player.playing:
		return
	var playback := _music_player.get_stream_playback() as AudioStreamGeneratorPlayback
	if playback == null:
		return
	var frames_available: int = playback.get_frames_available()
	for index in range(frames_available):
		var time_value: float = float(index) / MIX_RATE
		_music_phase_a += TAU * 55.0 / MIX_RATE
		_music_phase_b += TAU * 82.41 / MIX_RATE
		var slow_pulse: float = 0.72 + 0.28 * sin(_music_phase_b * 0.17)
		var sample_value: float = (sin(_music_phase_a) * 0.018 + sin(_music_phase_b) * 0.009) * slow_pulse
		var shimmer: float = sin(_music_phase_a * 8.0 + time_value) * 0.0015
		playback.push_frame(Vector2(sample_value + shimmer, sample_value + shimmer))


func _ensure_buses() -> void:
	for bus_name in BUS_NAMES:
		var bus_index: int = AudioServer.get_bus_index(bus_name)
		if bus_index == -1:
			AudioServer.add_bus()
			bus_index = AudioServer.get_bus_count() - 1
			AudioServer.set_bus_name(bus_index, bus_name)
			AudioServer.set_bus_send(bus_index, "Master")


func _create_music_player() -> void:
	_music_player = AudioStreamPlayer.new()
	_music_player.name = "ProceduralMenuAmbience"
	_music_player.bus = "Music"
	var stream := AudioStreamGenerator.new()
	stream.mix_rate = MIX_RATE
	stream.buffer_length = 0.65
	_music_player.stream = stream
	add_child(_music_player)


func play_menu_ambience() -> void:
	if not is_instance_valid(_music_player):
		return
	if not _music_player.playing:
		_music_player.play()
	_music_enabled = true


func stop_menu_ambience() -> void:
	_music_enabled = false
	if is_instance_valid(_music_player) and _music_player.playing:
		_music_player.stop()


func set_muted(muted: bool) -> void:
	_muted = muted
	AudioServer.set_bus_mute(AudioServer.get_bus_index("Master"), _muted)


func is_muted() -> bool:
	return _muted


func set_bus_volume(bus_name: String, linear_value: float) -> void:
	var bus_index: int = AudioServer.get_bus_index(bus_name)
	if bus_index < 0:
		return
	var safe_value: float = clampf(linear_value, 0.0, 1.0)
	AudioServer.set_bus_volume_db(bus_index, linear_to_db(maxf(safe_value, 0.0001)))


func play_ui_click() -> void:
	if not bool(SettingsManager.get_setting("ui_sounds_enabled", true)):
		return
	_play_tone(690.0, 0.055, 0.055, "UI")


func play_confirm() -> void:
	if not bool(SettingsManager.get_setting("ui_sounds_enabled", true)):
		return
	_play_tone(920.0, 0.12, 0.07, "UI")


func play_entry_chime() -> void:
	if not bool(SettingsManager.get_setting("ui_sounds_enabled", true)):
		return
	_play_tone(520.0, 0.22, 0.045, "SFX")


func play_cinematic_engine() -> void:
	if not bool(SettingsManager.get_setting("ui_sounds_enabled", true)):
		return
	_play_tone(98.0, 0.82, 0.065, "SFX")


func play_transition() -> void:
	if not bool(SettingsManager.get_setting("ui_sounds_enabled", true)):
		return
	_play_tone(440.0, 0.085, 0.045, "UI")


func _play_tone(frequency: float, duration: float, amplitude: float, bus_name: String) -> void:
	var player := AudioStreamPlayer.new()
	player.bus = bus_name
	var stream := AudioStreamGenerator.new()
	stream.mix_rate = MIX_RATE
	stream.buffer_length = maxf(duration + 0.08, 0.16)
	player.stream = stream
	add_child(player)
	player.play()
	var playback := player.get_stream_playback() as AudioStreamGeneratorPlayback
	if playback != null:
		var frame_count: int = int(MIX_RATE * duration)
		for frame_index in range(frame_count):
			var progress: float = float(frame_index) / float(maxi(frame_count, 1))
			var envelope: float = (1.0 - progress) * (1.0 - progress)
			var sample_value: float = sin(TAU * frequency * float(frame_index) / MIX_RATE) * amplitude * envelope
			playback.push_frame(Vector2(sample_value, sample_value))
	get_tree().create_timer(duration + 0.12).timeout.connect(func() -> void:
		if is_instance_valid(player):
			player.stop()
			player.queue_free()
	)
