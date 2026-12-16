package com.anchor.app.data.local

object SeedData {
    val pillars = listOf(
        PillarEntity("spiritual", "Spiritual", "Prayer, Scripture, gratitude and charity", "auto_awesome", 0xFFDCC99B, sortOrder = 0),
        PillarEntity("mental", "Mental", "Awareness, focus and resilience", "psychology", 0xFFB8ACD9, sortOrder = 1),
        PillarEntity("physical", "Physical", "Rest, movement and care for the body", "favorite", 0xFF9CBDB5, sortOrder = 2),
        PillarEntity("social", "Social", "Connection, communication and courage", "groups", 0xFFB9C5D8, sortOrder = 3),
        PillarEntity("character", "Character & discipline", "Responsibility, honesty and perseverance", "shield", 0xFFADC9EE, sortOrder = 4),
    )

    val exercises = listOf(
        ExerciseEntity("barbell_squat", "Barbell squat", "Agachamento com barra", "Legs", "barbell"),
        ExerciseEntity("goblet_squat", "Goblet squat", "Agachamento goblet", "Legs", "dumbbell"),
        ExerciseEntity("leg_press", "Leg press", "Leg press", "Legs", "machine"),
        ExerciseEntity("romanian_deadlift", "Romanian deadlift", "Levantamento terra romeno", "Legs", "barbell"),
        ExerciseEntity("bench_press", "Bench press", "Supino reto", "Chest", "barbell"),
        ExerciseEntity("incline_db_press", "Incline dumbbell press", "Supino inclinado com halteres", "Chest", "dumbbell"),
        ExerciseEntity("push_up", "Push-up", "Flexão de braço", "Chest", "bodyweight"),
        ExerciseEntity("lat_pulldown", "Lat pulldown", "Puxada alta", "Back", "machine"),
        ExerciseEntity("seated_row", "Seated cable row", "Remada baixa", "Back", "cable"),
        ExerciseEntity("deadlift", "Deadlift", "Levantamento terra", "Back", "barbell"),
        ExerciseEntity("overhead_press", "Overhead press", "Desenvolvimento", "Shoulders", "barbell"),
        ExerciseEntity("lateral_raise", "Lateral raise", "Elevação lateral", "Shoulders", "dumbbell"),
        ExerciseEntity("biceps_curl", "Biceps curl", "Rosca bíceps", "Arms", "dumbbell"),
        ExerciseEntity("triceps_pushdown", "Triceps pushdown", "Tríceps na polia", "Arms", "cable"),
        ExerciseEntity("plank", "Plank", "Prancha", "Core", "bodyweight"),
        ExerciseEntity("calf_raise", "Calf raise", "Elevação de panturrilha", "Legs", "machine"),
    )

    val skins = listOf(
        CosmeticSkinEntity("anchor_blue", "Anchor Blue", "Azul Anchor", "The calm original palette", "A paleta original serena", "default", 0, 0xFFADC9EEL, 0xFFDCC99BL, 0xFF9CBDB5L, 0, true),
        CosmeticSkinEntity("olive_grove", "Olive Grove", "Bosque de Oliveiras", "A quiet green and warm stone palette", "Verdes serenos e tons de pedra", "everyday", 4, 0xFF94B5A0L, 0xFFD5C6A0L, 0xFFB0C5B4L, 1),
        CosmeticSkinEntity("quiet_dawn", "Quiet Dawn", "Amanhecer Tranquilo", "Soft blue before the day begins", "Azul suave antes do dia começar", "everyday", 7, 0xFF91B4D8L, 0xFFE0C790L, 0xFF9FC7C1L, 2),
        CosmeticSkinEntity("desert_path", "Desert Path", "Caminho do Deserto", "A grounded sand and sage palette", "Areia e sálvia em tons equilibrados", "steadfast", 14, 0xFFC9AA78L, 0xFF9CB99EL, 0xFFD6C7A9L, 3),
        CosmeticSkinEntity("mountain_dusk", "Mountain Dusk", "Crepúsculo na Montanha", "Deep violet with a gentle horizon", "Violeta profundo com horizonte sereno", "steadfast", 20, 0xFFB4A6D3L, 0xFFE0C994L, 0xFF9ABBB3L, 4),
        CosmeticSkinEntity("pilgrim_gold", "Pilgrim Gold", "Dourado Peregrino", "Warm light for a long journey", "Luz acolhedora para uma longa jornada", "pilgrim", 35, 0xFFD8B86EL, 0xFFB3C9E5L, 0xFF9FBFB4L, 5),
        CosmeticSkinEntity("deep_sea", "Deep Sea", "Mar Profundo", "A steady blue-green palette", "Uma paleta firme entre azul e verde", "pilgrim", 55, 0xFF80B9C6L, 0xFFE3C995L, 0xFF92B8AEL, 6),
        CosmeticSkinEntity("jubilee", "Jubilee", "Jubileu", "A bright, restrained celebration palette", "Cores luminosas para uma celebração discreta", "jubilee", 90, 0xFFDAC17AL, 0xFFB3A5D0L, 0xFF89B7A8L, 7),
    )
}
