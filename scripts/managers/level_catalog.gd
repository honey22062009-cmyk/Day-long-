extends Node

const LEVELS: Array[Dictionary] = [
	{
		"id": "neon_grid",
		"name": "NEON GRID",
		"description": "A clean high-speed test grid with long sightlines and electric blue architecture.",
		"available": false,
		"selectable": true,
		"scene_path": "",
		"preview_path": "",
		"status": "PREVIEW ONLY"
	},
	{
		"id": "cyber_vault",
		"name": "CYBER VAULT",
		"description": "A sealed industrial vault planned for close-quarters rider battles.",
		"available": false,
		"selectable": true,
		"scene_path": "",
		"preview_path": "",
		"status": "UPCOMING"
	},
	{
		"id": "dark_sector",
		"name": "DARK SECTOR",
		"description": "A low-visibility sector with red-lit structures and broad outer lanes.",
		"available": false,
		"selectable": true,
		"scene_path": "",
		"preview_path": "",
		"status": "UPCOMING"
	},
	{
		"id": "core_arena",
		"name": "CORE ARENA",
		"description": "A central competition stage designed for larger rider counts.",
		"available": false,
		"selectable": true,
		"scene_path": "",
		"preview_path": "",
		"status": "UPCOMING"
	}
]


func get_levels() -> Array[Dictionary]:
	var result: Array[Dictionary] = []
	for entry in LEVELS:
		result.append(entry.duplicate(true))
	return result


func get_level(level_id: String) -> Dictionary:
	for entry in LEVELS:
		if String(entry.get("id", "")) == level_id:
			return entry.duplicate(true)
	return {}


func is_level_available(level_id: String) -> bool:
	var entry: Dictionary = get_level(level_id)
	return bool(entry.get("available", false)) and not String(entry.get("scene_path", "")).is_empty()
