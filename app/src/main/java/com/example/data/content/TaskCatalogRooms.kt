package com.example.data.content

import com.example.model.CleaningTask
import com.example.model.EnergyLevel
import com.example.model.RoomType
import com.example.model.TaskCategory

internal val roomTasksBedroomKitchenBathroom: List<CleaningTask> = listOf(
    // ================= BEDROOM (16 tasks) =================
    CleaningTask(
        id = "bed_01",
        title = "Collect visible bedroom trash",
        applicableRooms = setOf(RoomType.BEDROOM),
        category = TaskCategory.TRASH_AND_CLEAR,
        durationMinutes = 2,
        effortLevel = EnergyLevel.LOW,
        priority = 10,
        instructions = "Walk once around the bed and dresser with a small bag, gathering tissues, receipts, tags, and empty wrappers without sorting anything else."
    ),
    CleaningTask(
        id = "bed_02",
        title = "Gather laundry into the hamper",
        applicableRooms = setOf(RoomType.BEDROOM),
        category = TaskCategory.TEXTILES,
        durationMinutes = 3,
        effortLevel = EnergyLevel.LOW,
        priority = 9,
        instructions = "Pick up clothes from the floor, chair, and bed edges. Drop worn items directly into the hamper and hang up any clean outerwear."
    ),
    CleaningTask(
        id = "bed_03",
        title = "Clear nightstands & dresser surface",
        applicableRooms = setOf(RoomType.BEDROOM),
        category = TaskCategory.SURFACE_TIDY,
        durationMinutes = 3,
        effortLevel = EnergyLevel.LOW,
        priority = 9,
        instructions = "Carry mugs or water glasses toward the kitchen, place stray items in a small basket, and leave only essentials like a lamp, book, and charger."
    ),
    CleaningTask(
        id = "bed_04",
        title = "Wipe nightstand & dresser tops",
        applicableRooms = setOf(RoomType.BEDROOM),
        category = TaskCategory.SANITATION,
        durationMinutes = 2,
        effortLevel = EnergyLevel.LOW,
        priority = 7,
        dependsOnIds = listOf("bed_03"),
        instructions = "Lightly dampen a clean microfiber cloth with plain water or a drop of mild soap and wipe flat furniture surfaces from back to front.",
        safetyNote = "Use only plain water or a single mild wood-safe cleaner; never mix cleaning sprays."
    ),
    CleaningTask(
        id = "bed_05",
        title = "Clear shoes & items off the bedroom floor",
        applicableRooms = setOf(RoomType.BEDROOM),
        category = TaskCategory.SURFACE_TIDY,
        durationMinutes = 3,
        effortLevel = EnergyLevel.MODERATE,
        priority = 8,
        instructions = "Line up shoes along the closet edge or entryway and lift bags, books, or stray objects off main walking paths."
    ),
    CleaningTask(
        id = "bed_06",
        title = "Pull duvet smooth & fluff pillows",
        applicableRooms = setOf(RoomType.BEDROOM),
        category = TaskCategory.TEXTILES,
        durationMinutes = 2,
        effortLevel = EnergyLevel.LOW,
        priority = 10,
        instructions = "Shake out the duvet, pull it evenly toward the headboard, fold back the top edge neatly, and arrange pillows upright."
    ),
    CleaningTask(
        id = "bed_07",
        title = "Return bedroom cups & dishes to kitchen",
        applicableRooms = setOf(RoomType.BEDROOM),
        category = TaskCategory.DISHES_AND_FOOD,
        durationMinutes = 2,
        effortLevel = EnergyLevel.LOW,
        priority = 9,
        instructions = "Collect every mug, water bottle, and snack bowl from the room and place them by the kitchen sink."
    ),
    CleaningTask(
        id = "bed_08",
        title = "Sort one nightstand or top dresser drawer",
        applicableRooms = setOf(RoomType.BEDROOM),
        category = TaskCategory.DECLUTTER,
        durationMinutes = 5,
        effortLevel = EnergyLevel.LOW,
        priority = 6,
        instructions = "Empty just one drawer onto the bed, discard dried pens, old receipts, or broken items, and place daily items neatly back toward the front."
    ),
    CleaningTask(
        id = "bed_09",
        title = "Edit ten closet hangers for release",
        applicableRooms = setOf(RoomType.BEDROOM),
        category = TaskCategory.DECLUTTER,
        durationMinutes = 6,
        effortLevel = EnergyLevel.MODERATE,
        priority = 5,
        instructions = "Scan one short section of your closet and pull out up to five worn, ill-fitting, or unworn garments for a donation bag."
    ),
    CleaningTask(
        id = "bed_10",
        title = "Dust headboard, lampshades & window sill",
        applicableRooms = setOf(RoomType.BEDROOM),
        category = TaskCategory.SANITATION,
        durationMinutes = 3,
        effortLevel = EnergyLevel.MODERATE,
        priority = 6,
        instructions = "Use a dry or lightly dampened microfiber cloth to sweep dust off the headboard ledge, lamp base, and window sill."
    ),
    CleaningTask(
        id = "bed_11",
        title = "Vacuum or sweep bedroom floor",
        applicableRooms = setOf(RoomType.BEDROOM),
        category = TaskCategory.FLOOR_AND_AIR,
        durationMinutes = 5,
        effortLevel = EnergyLevel.HIGH,
        priority = 7,
        dependsOnIds = listOf("bed_05"),
        instructions = "Vacuum or sweep open floor walkways, around the bed perimeter, and near the closet threshold."
    ),
    CleaningTask(
        id = "bed_12",
        title = "Strip used bedsheets into hamper",
        applicableRooms = setOf(RoomType.BEDROOM),
        category = TaskCategory.TEXTILES,
        durationMinutes = 3,
        effortLevel = EnergyLevel.MODERATE,
        priority = 7,
        instructions = "Remove pillowcases, fitted sheet, and top sheet, folding them loosely into the laundry basket so the mattress can air briefly."
    ),
    CleaningTask(
        id = "bed_13",
        title = "Put on fresh bedsheets & pillowcases",
        applicableRooms = setOf(RoomType.BEDROOM),
        category = TaskCategory.TEXTILES,
        durationMinutes = 5,
        effortLevel = EnergyLevel.HIGH,
        priority = 7,
        dependsOnIds = listOf("bed_12"),
        instructions = "Fit fresh corners snugly around the mattress, slip clean pillowcases onto pillows, and smooth the duvet over the top."
    ),
    CleaningTask(
        id = "bed_14",
        title = "Fold & put away one small stack of clean clothes",
        applicableRooms = setOf(RoomType.BEDROOM),
        category = TaskCategory.ORGANIZATION,
        durationMinutes = 5,
        effortLevel = EnergyLevel.LOW,
        priority = 7,
        instructions = "Sit comfortably and fold just five to ten clean garments from the clean pile, tucking them directly into their drawer or shelf."
    ),
    CleaningTask(
        id = "bed_15",
        title = "Open curtains & refresh bedroom air",
        applicableRooms = setOf(RoomType.BEDROOM),
        category = TaskCategory.FLOOR_AND_AIR,
        durationMinutes = 1,
        effortLevel = EnergyLevel.LOW,
        priority = 8,
        instructions = "Draw back curtains to invite daylight and crack a window briefly (weather permitting) to circulate fresh air."
    ),
    CleaningTask(
        id = "bed_16",
        title = "Organize charging cords & bedside essentials",
        applicableRooms = setOf(RoomType.BEDROOM),
        category = TaskCategory.ORGANIZATION,
        durationMinutes = 3,
        effortLevel = EnergyLevel.LOW,
        priority = 6,
        instructions = "Untangle bedside cables, clip or tuck the charger neatly beside the table, and group lip balm, glasses, or books in one small tray."
    ),

    // ================= KITCHEN (16 tasks) =================
    CleaningTask(
        id = "kit_01",
        title = "Clear kitchen trash & food wrappers",
        applicableRooms = setOf(RoomType.KITCHEN),
        category = TaskCategory.TRASH_AND_CLEAR,
        durationMinutes = 2,
        effortLevel = EnergyLevel.LOW,
        priority = 10,
        instructions = "Sweep open packaging, tea bags, produce peels, and expired takeout containers off counters into the trash and recycling bins."
    ),
    CleaningTask(
        id = "kit_02",
        title = "Empty full kitchen trash & replace liner",
        applicableRooms = setOf(RoomType.KITCHEN),
        category = TaskCategory.TRASH_AND_CLEAR,
        durationMinutes = 3,
        effortLevel = EnergyLevel.MODERATE,
        priority = 8,
        instructions = "Tie up the full trash liner, set it by the door or bin area, and fit a fresh bag securely around the rim."
    ),
    CleaningTask(
        id = "kit_03",
        title = "Clear kitchen counters & put away dry items",
        applicableRooms = setOf(RoomType.KITCHEN),
        category = TaskCategory.SURFACE_TIDY,
        durationMinutes = 4,
        effortLevel = EnergyLevel.LOW,
        priority = 9,
        instructions = "Return pantry jars, olive oil, bread, and small appliances to their spots, and place non-kitchen items into a single carry basket."
    ),
    CleaningTask(
        id = "kit_04",
        title = "Stack, rinse, or load dirty dishes",
        applicableRooms = setOf(RoomType.KITCHEN),
        category = TaskCategory.DISHES_AND_FOOD,
        durationMinutes = 5,
        effortLevel = EnergyLevel.MODERATE,
        priority = 10,
        instructions = "Scrape leftover food into compost or trash, load dishwasher-safe items efficiently, or neatly stack and soak pots in warm soapy water."
    ),
    CleaningTask(
        id = "kit_05",
        title = "Wipe primary kitchen counters",
        applicableRooms = setOf(RoomType.KITCHEN),
        category = TaskCategory.SANITATION,
        durationMinutes = 3,
        effortLevel = EnergyLevel.LOW,
        priority = 9,
        dependsOnIds = listOf("kit_03"),
        instructions = "Wipe cleared prep counters using warm water with a small drop of mild dish soap, brushing crumbs neatly into your hand or compost.",
        safetyNote = "Use mild dish soap and warm water or a single food-safe cleaner; never mix cleaning agents."
    ),
    CleaningTask(
        id = "kit_06",
        title = "Wipe down stovetop & backsplash",
        applicableRooms = setOf(RoomType.KITCHEN),
        category = TaskCategory.SANITATION,
        durationMinutes = 4,
        effortLevel = EnergyLevel.MODERATE,
        priority = 7,
        dependsOnIds = listOf("kit_03"),
        instructions = "Ensure burners are completely cool, lift loose crumbs, and wipe splatters with a damp cloth and mild dish soap, then dry with a clean towel.",
        safetyNote = "Confirm all burners are cool and switched off before wiping."
    ),
    CleaningTask(
        id = "kit_07",
        title = "Put away clean dishes from drying rack or dishwasher",
        applicableRooms = setOf(RoomType.KITCHEN),
        category = TaskCategory.DISHES_AND_FOOD,
        durationMinutes = 4,
        effortLevel = EnergyLevel.LOW,
        priority = 8,
        instructions = "Unload dry mugs, plates, and cutlery straight into cabinets so the sink area has immediate landing room."
    ),
    CleaningTask(
        id = "kit_08",
        title = "Quick check of one refrigerator shelf",
        applicableRooms = setOf(RoomType.KITCHEN),
        category = TaskCategory.DECLUTTER,
        durationMinutes = 4,
        effortLevel = EnergyLevel.LOW,
        priority = 6,
        instructions = "Focus on a single fridge shelf: discard clearly expired items, wipe any sticky jar ring with a warm damp cloth, and group leftovers in front."
    ),
    CleaningTask(
        id = "kit_09",
        title = "Declutter one kitchen utensil or junk drawer",
        applicableRooms = setOf(RoomType.KITCHEN),
        category = TaskCategory.DECLUTTER,
        durationMinutes = 5,
        effortLevel = EnergyLevel.LOW,
        priority = 5,
        instructions = "Pull out stray takeout packets, broken clips, and duplicate gadgets from one drawer, then arrange the tools you reach for daily."
    ),
    CleaningTask(
        id = "kit_10",
        title = "Rinse & freshen the kitchen sink basin",
        applicableRooms = setOf(RoomType.KITCHEN),
        category = TaskCategory.SANITATION,
        durationMinutes = 2,
        effortLevel = EnergyLevel.LOW,
        priority = 8,
        dependsOnIds = listOf("kit_04"),
        instructions = "Empty the sink strainer, wash the basin and faucet handle with mild dish soap and warm water, rinse well, and buff dry with a towel."
    ),
    CleaningTask(
        id = "kit_11",
        title = "Wipe dining table & straighten chairs",
        applicableRooms = setOf(RoomType.KITCHEN),
        category = TaskCategory.SURFACE_TIDY,
        durationMinutes = 3,
        effortLevel = EnergyLevel.LOW,
        priority = 8,
        instructions = "Clear stray napkins or mail from the dining table, wipe the surface with a damp cloth, and tuck chairs evenly under the table."
    ),
    CleaningTask(
        id = "kit_12",
        title = "Sweep kitchen floor & under toe-kicks",
        applicableRooms = setOf(RoomType.KITCHEN),
        category = TaskCategory.FLOOR_AND_AIR,
        durationMinutes = 4,
        effortLevel = EnergyLevel.MODERATE,
        priority = 7,
        dependsOnIds = listOf("kit_05"),
        instructions = "Sweep along cabinet edges, around the stove, and under the dining table, collecting crumbs into a dustpan."
    ),
    CleaningTask(
        id = "kit_13",
        title = "Wipe microwave interior & appliance fronts",
        applicableRooms = setOf(RoomType.KITCHEN),
        category = TaskCategory.SANITATION,
        durationMinutes = 4,
        effortLevel = EnergyLevel.MODERATE,
        priority = 6,
        instructions = "Wipe the microwave turntable and interior with warm soapy water, then quickly buff fingerprints from the refrigerator and oven handles."
    ),
    CleaningTask(
        id = "kit_14",
        title = "Swap kitchen dish towel & rinse sponge",
        applicableRooms = setOf(RoomType.KITCHEN),
        category = TaskCategory.TEXTILES,
        durationMinutes = 1,
        effortLevel = EnergyLevel.LOW,
        priority = 7,
        instructions = "Toss the damp dish towel into laundry, hang a fresh dry cloth, and rinse and squeeze the dish sponge upright so it dries cleanly."
    ),
    CleaningTask(
        id = "kit_15",
        title = "Organize pantry snack or tea shelf",
        applicableRooms = setOf(RoomType.KITCHEN),
        category = TaskCategory.ORGANIZATION,
        durationMinutes = 5,
        effortLevel = EnergyLevel.MODERATE,
        priority = 5,
        instructions = "Group open boxes, grains, or teas on one pantry shelf, recycle empty cartons, and place items that need finishing soon at eye level."
    ),
    CleaningTask(
        id = "kit_16",
        title = "Damp-mop high-traffic kitchen floor spots",
        applicableRooms = setOf(RoomType.KITCHEN),
        category = TaskCategory.FLOOR_AND_AIR,
        durationMinutes = 6,
        effortLevel = EnergyLevel.HIGH,
        priority = 5,
        dependsOnIds = listOf("kit_12"),
        instructions = "Spot-mop near the sink, stove, and trash bin using warm water and a tiny amount of floor-safe mild soap, letting it air-dry.",
        safetyNote = "Use a single mild floor cleaner diluted per label directions; keep walkways clear until dry."
    ),

    // ================= BATHROOM (16 tasks) =================
    CleaningTask(
        id = "bath_01",
        title = "Empty bathroom wastebasket & gather wrappers",
        applicableRooms = setOf(RoomType.BATHROOM),
        category = TaskCategory.TRASH_AND_CLEAR,
        durationMinutes = 2,
        effortLevel = EnergyLevel.LOW,
        priority = 10,
        instructions = "Collect empty toilet rolls, floss picks, and packaging from the counter and shower ledge, empty the bin, and replace the liner."
    ),
    CleaningTask(
        id = "bath_02",
        title = "Gather damp towels & laundry from bathroom",
        applicableRooms = setOf(RoomType.BATHROOM),
        category = TaskCategory.TEXTILES,
        durationMinutes = 2,
        effortLevel = EnergyLevel.LOW,
        priority = 9,
        instructions = "Hang reusable bath towels neatly on hooks or bars to dry fully, and drop used hand towels or clothes into the hamper."
    ),
    CleaningTask(
        id = "bath_03",
        title = "Clear bathroom vanity counter",
        applicableRooms = setOf(RoomType.BATHROOM),
        category = TaskCategory.SURFACE_TIDY,
        durationMinutes = 2,
        effortLevel = EnergyLevel.LOW,
        priority = 9,
        instructions = "Return daily toiletries, brushes, and skincare bottles to their drawer or tray so the entire counter surface is open."
    ),
    CleaningTask(
        id = "bath_04",
        title = "Wipe vanity countertop & faucet",
        applicableRooms = setOf(RoomType.BATHROOM),
        category = TaskCategory.SANITATION,
        durationMinutes = 2,
        effortLevel = EnergyLevel.LOW,
        priority = 9,
        dependsOnIds = listOf("bath_03"),
        instructions = "Wipe the cleared countertop, soap dispenser base, and faucet handles with a damp microfiber cloth and mild soap.",
        safetyNote = "Use one mild cleaner at a time and keep the room ventilated; never mix bleach with vinegar or ammonia."
    ),
    CleaningTask(
        id = "bath_05",
        title = "Clean bathroom sink basin",
        applicableRooms = setOf(RoomType.BATHROOM),
        category = TaskCategory.SANITATION,
        durationMinutes = 3,
        effortLevel = EnergyLevel.LOW,
        priority = 9,
        dependsOnIds = listOf("bath_03"),
        instructions = "Wash toothpaste spots and soap film around the sink bowl and drain rim using mild soap and warm water, then rinse clean."
    ),
    CleaningTask(
        id = "bath_06",
        title = "Wipe bathroom mirror streak-free",
        applicableRooms = setOf(RoomType.BATHROOM),
        category = TaskCategory.SANITATION,
        durationMinutes = 2,
        effortLevel = EnergyLevel.LOW,
        priority = 8,
        instructions = "Lightly mist water onto a clean microfiber cloth (avoiding soaking edges) and wipe the mirror in smooth S-strokes, buffing dry."
    ),
    CleaningTask(
        id = "bath_07",
        title = "Refresh toilet exterior & bowl",
        applicableRooms = setOf(RoomType.BATHROOM),
        category = TaskCategory.SANITATION,
        durationMinutes = 4,
        effortLevel = EnergyLevel.MODERATE,
        priority = 8,
        instructions = "Use a dedicated cloth or paper towel with a single mild bathroom cleaner on the handle, lid, and seat, then brush inside the bowl.",
        safetyNote = "Never mix toilet cleaners with bleach or other products. Wash hands thoroughly afterward."
    ),
    CleaningTask(
        id = "bath_08",
        title = "Declutter expired toiletries in one vanity shelf",
        applicableRooms = setOf(RoomType.BATHROOM),
        category = TaskCategory.DECLUTTER,
        durationMinutes = 5,
        effortLevel = EnergyLevel.LOW,
        priority = 6,
        instructions = "Check one shelf or cabinet basket for dried-out products, empty travel bottles, or past-date toiletries and discard responsibly."
    ),
    CleaningTask(
        id = "bath_09",
        title = "Lift bath mat & clear bathroom floor",
        applicableRooms = setOf(RoomType.BATHROOM),
        category = TaskCategory.SURFACE_TIDY,
        durationMinutes = 2,
        effortLevel = EnergyLevel.LOW,
        priority = 7,
        instructions = "Shake the bath mat lightly over the tub or outdoors, drape it neatly over the tub edge, and move scales or bins aside."
    ),
    CleaningTask(
        id = "bath_10",
        title = "Tidy shower caddy & rinse tub ledge",
        applicableRooms = setOf(RoomType.BATHROOM),
        category = TaskCategory.DECLUTTER,
        durationMinutes = 3,
        effortLevel = EnergyLevel.MODERATE,
        priority = 7,
        instructions = "Toss empty shampoo bottles, line up active bottles cleanly, and rinse away loose soap residue from the shower ledge."
    ),
    CleaningTask(
        id = "bath_11",
        title = "Sweep or wipe bathroom floor",
        applicableRooms = setOf(RoomType.BATHROOM),
        category = TaskCategory.FLOOR_AND_AIR,
        durationMinutes = 4,
        effortLevel = EnergyLevel.MODERATE,
        priority = 7,
        dependsOnIds = listOf("bath_09"),
        instructions = "Sweep up dust and hair around corners and baseboards, then wipe spots with a damp cloth and replace the bath mat once dry."
    ),
    CleaningTask(
        id = "bath_12",
        title = "Hang a fresh hand towel & restock paper rolls",
        applicableRooms = setOf(RoomType.BATHROOM),
        category = TaskCategory.TEXTILES,
        durationMinutes = 2,
        effortLevel = EnergyLevel.LOW,
        priority = 8,
        instructions = "Replace the hand towel with a crisp dry one and ensure spare toilet paper and hand soap are stocked within reach."
    ),
    CleaningTask(
        id = "bath_13",
        title = "Squeegee or wipe shower glass & walls",
        applicableRooms = setOf(RoomType.BATHROOM),
        category = TaskCategory.SANITATION,
        durationMinutes = 5,
        effortLevel = EnergyLevel.HIGH,
        priority = 6,
        instructions = "Spray water or a single mild soap-scum cleaner on shower tiles and glass, wipe gently with a non-scratch sponge, and rinse thoroughly.",
        safetyNote = "Run the exhaust fan or crack a window while cleaning shower surfaces."
    ),
    CleaningTask(
        id = "bath_14",
        title = "Organize daily skincare & grooming tray",
        applicableRooms = setOf(RoomType.BATHROOM),
        category = TaskCategory.ORGANIZATION,
        durationMinutes = 3,
        effortLevel = EnergyLevel.LOW,
        priority = 6,
        instructions = "Group morning and evening staples in a small tray or cup so only items used daily remain on the counter."
    ),
    CleaningTask(
        id = "bath_15",
        title = "Wipe light switches, door handle & towel hooks",
        applicableRooms = setOf(RoomType.BATHROOM),
        category = TaskCategory.SANITATION,
        durationMinutes = 2,
        effortLevel = EnergyLevel.LOW,
        priority = 6,
        instructions = "Use a lightly dampened cloth (never dripping wet near electrical switches) to freshen high-touch handles and switch plates."
    ),
    CleaningTask(
        id = "bath_16",
        title = "Organize under-sink supplies neatly",
        applicableRooms = setOf(RoomType.BATHROOM),
        category = TaskCategory.ORGANIZATION,
        durationMinutes = 6,
        effortLevel = EnergyLevel.HIGH,
        priority = 5,
        instructions = "Group extra soap, cloths, and paper goods into open bins under the sink, keeping any cleaning products upright and clearly labeled."
    )
)
