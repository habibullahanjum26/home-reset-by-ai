package com.example.data.content

import com.example.model.CleaningTask
import com.example.model.EnergyLevel
import com.example.model.RoomType
import com.example.model.TaskCategory

internal val roomTasksLivingOfficeCustom: List<CleaningTask> = listOf(
    // ================= LIVING ROOM (16 tasks) =================
    CleaningTask(
        id = "liv_01",
        title = "Collect visible living room trash & mail scraps",
        applicableRooms = setOf(RoomType.LIVING_ROOM),
        category = TaskCategory.TRASH_AND_CLEAR,
        durationMinutes = 2,
        effortLevel = EnergyLevel.LOW,
        priority = 10,
        instructions = "Walk the seating area with a small bag to pick up snack wrappers, tissues, junk envelopes, and stray tags."
    ),
    CleaningTask(
        id = "liv_02",
        title = "Gather mugs, glasses & snack bowls",
        applicableRooms = setOf(RoomType.LIVING_ROOM),
        category = TaskCategory.DISHES_AND_FOOD,
        durationMinutes = 2,
        effortLevel = EnergyLevel.LOW,
        priority = 10,
        instructions = "Check side tables, bookshelves, and coffee table for cups or dishes and carry them all to the kitchen sink in one trip."
    ),
    CleaningTask(
        id = "liv_03",
        title = "Clear coffee table & coasters",
        applicableRooms = setOf(RoomType.LIVING_ROOM),
        category = TaskCategory.SURFACE_TIDY,
        durationMinutes = 3,
        effortLevel = EnergyLevel.LOW,
        priority = 9,
        instructions = "Stack books neatly, gather remotes onto one tray, and move stray objects into a temporary basket so the tabletop feels open."
    ),
    CleaningTask(
        id = "liv_04",
        title = "Fold throw blankets & straighten sofa cushions",
        applicableRooms = setOf(RoomType.LIVING_ROOM),
        category = TaskCategory.TEXTILES,
        durationMinutes = 3,
        effortLevel = EnergyLevel.LOW,
        priority = 10,
        instructions = "Shake and fold throws cleanly over the armrest or basket, plump back cushions, and align sofa pillows evenly."
    ),
    CleaningTask(
        id = "liv_05",
        title = "Wipe coffee table & side tables",
        applicableRooms = setOf(RoomType.LIVING_ROOM),
        category = TaskCategory.SANITATION,
        durationMinutes = 2,
        effortLevel = EnergyLevel.LOW,
        priority = 8,
        dependsOnIds = listOf("liv_03"),
        instructions = "Use a soft microfiber cloth lightly dampened with plain water or surface-safe soap to remove cup rings and dust.",
        safetyNote = "Use a single surface-appropriate cleaner; dry wood surfaces promptly."
    ),
    CleaningTask(
        id = "liv_06",
        title = "Basket out-of-room items for one-trip return",
        applicableRooms = setOf(RoomType.LIVING_ROOM),
        category = TaskCategory.SURFACE_TIDY,
        durationMinutes = 3,
        effortLevel = EnergyLevel.LOW,
        priority = 8,
        instructions = "Place shoes, sweaters, toys, or office gear that belong elsewhere into one basket, then deliver them in a single calm loop."
    ),
    CleaningTask(
        id = "liv_07",
        title = "Clear floor walkways & under seating",
        applicableRooms = setOf(RoomType.LIVING_ROOM),
        category = TaskCategory.SURFACE_TIDY,
        durationMinutes = 3,
        effortLevel = EnergyLevel.MODERATE,
        priority = 8,
        instructions = "Lift stray bags, magazines, or cords off the rug and tuck footstools neatly so main walking lanes are completely open."
    ),
    CleaningTask(
        id = "liv_08",
        title = "Dust media console, shelves & lamp bases",
        applicableRooms = setOf(RoomType.LIVING_ROOM),
        category = TaskCategory.SANITATION,
        durationMinutes = 4,
        effortLevel = EnergyLevel.MODERATE,
        priority = 6,
        instructions = "Run a dry microfiber cloth along the TV stand, open shelf fronts, and picture frames, working from higher shelves downward."
    ),
    CleaningTask(
        id = "liv_09",
        title = "Declutter magazine stack or console drawer",
        applicableRooms = setOf(RoomType.LIVING_ROOM),
        category = TaskCategory.DECLUTTER,
        durationMinutes = 5,
        effortLevel = EnergyLevel.LOW,
        priority = 6,
        instructions = "Recycle outdated catalogs, flyers, and manuals from one pile or drawer, keeping only items you genuinely reference."
    ),
    CleaningTask(
        id = "liv_10",
        title = "Tidy entryway drop zone near living area",
        applicableRooms = setOf(RoomType.LIVING_ROOM),
        category = TaskCategory.ORGANIZATION,
        durationMinutes = 4,
        effortLevel = EnergyLevel.MODERATE,
        priority = 7,
        instructions = "Pair up shoes, hang jackets on hooks, place keys in a dish, and recycle unwanted mail near the front door."
    ),
    CleaningTask(
        id = "liv_11",
        title = "Vacuum or sweep living room floor & rug",
        applicableRooms = setOf(RoomType.LIVING_ROOM),
        category = TaskCategory.FLOOR_AND_AIR,
        durationMinutes = 6,
        effortLevel = EnergyLevel.HIGH,
        priority = 7,
        dependsOnIds = listOf("liv_07"),
        instructions = "Vacuum the main rug and sweep hard-floor borders around sofa legs and entry walkways."
    ),
    CleaningTask(
        id = "liv_12",
        title = "Wipe remotes, game controllers & light switches",
        applicableRooms = setOf(RoomType.LIVING_ROOM),
        category = TaskCategory.SANITATION,
        durationMinutes = 2,
        effortLevel = EnergyLevel.LOW,
        priority = 6,
        instructions = "Lightly wipe high-touch remotes and switch plates with a barely damp microfiber cloth to lift fingerprints safely."
    ),
    CleaningTask(
        id = "liv_13",
        title = "Corral living room charging cables & tech",
        applicableRooms = setOf(RoomType.LIVING_ROOM),
        category = TaskCategory.ORGANIZATION,
        durationMinutes = 3,
        effortLevel = EnergyLevel.LOW,
        priority = 6,
        instructions = "Coil loose phone or laptop cords cleanly and tuck spare adapters inside a small drawer or cable box."
    ),
    CleaningTask(
        id = "liv_14",
        title = "Edit one bookshelf row or decor surface",
        applicableRooms = setOf(RoomType.LIVING_ROOM),
        category = TaskCategory.DECLUTTER,
        durationMinutes = 5,
        effortLevel = EnergyLevel.MODERATE,
        priority = 5,
        instructions = "Straighten leaning books on one shelf, pull out books you are ready to pass along, and leave a little open space for visual calm."
    ),
    CleaningTask(
        id = "liv_15",
        title = "Refresh sofa crevices & upholstery crumbs",
        applicableRooms = setOf(RoomType.LIVING_ROOM),
        category = TaskCategory.FLOOR_AND_AIR,
        durationMinutes = 4,
        effortLevel = EnergyLevel.MODERATE,
        priority = 6,
        instructions = "Brush or handheld-vacuum crumbs from between sofa cushions and smooth the fabric neatly afterward."
    ),
    CleaningTask(
        id = "liv_16",
        title = "Open blinds & check houseplants or fresh air",
        applicableRooms = setOf(RoomType.LIVING_ROOM),
        category = TaskCategory.FLOOR_AND_AIR,
        durationMinutes = 2,
        effortLevel = EnergyLevel.LOW,
        priority = 7,
        instructions = "Open window blinds evenly, trim any dried leaves from houseplants, and let fresh air circulate for a few minutes."
    ),

    // ================= HOME OFFICE (16 tasks) =================
    CleaningTask(
        id = "off_01",
        title = "Toss desk trash, sticky notes & scrap paper",
        applicableRooms = setOf(RoomType.HOME_OFFICE),
        category = TaskCategory.TRASH_AND_CLEAR,
        durationMinutes = 2,
        effortLevel = EnergyLevel.LOW,
        priority = 10,
        instructions = "Recycle obsolete sticky notes, shipping envelopes, and scrap sheets, and empty the small desk bin if full."
    ),
    CleaningTask(
        id = "off_02",
        title = "Clear mugs & water bottles from workspace",
        applicableRooms = setOf(RoomType.HOME_OFFICE),
        category = TaskCategory.DISHES_AND_FOOD,
        durationMinutes = 2,
        effortLevel = EnergyLevel.LOW,
        priority = 9,
        instructions = "Collect every coffee mug, snack plate, and extra water bottle from your desk and take them to the kitchen."
    ),
    CleaningTask(
        id = "off_03",
        title = "Clear desktop surface of stray items",
        applicableRooms = setOf(RoomType.HOME_OFFICE),
        category = TaskCategory.SURFACE_TIDY,
        durationMinutes = 3,
        effortLevel = EnergyLevel.LOW,
        priority = 10,
        instructions = "Gather loose papers into one neat stack, place pens into a single cup, and move non-work items off the primary desk zone."
    ),
    CleaningTask(
        id = "off_04",
        title = "Wipe desktop & monitor stand",
        applicableRooms = setOf(RoomType.HOME_OFFICE),
        category = TaskCategory.SANITATION,
        durationMinutes = 2,
        effortLevel = EnergyLevel.LOW,
        priority = 8,
        dependsOnIds = listOf("off_03"),
        instructions = "Wipe the cleared desktop surface and desk mat with a lightly dampened microfiber cloth, drying carefully around electronics.",
        safetyNote = "Keep moisture away from power strips, keyboards, and ports."
    ),
    CleaningTask(
        id = "off_05",
        title = "Sort one paper stack into Action, File, or Recycle",
        applicableRooms = setOf(RoomType.HOME_OFFICE),
        category = TaskCategory.DECLUTTER,
        durationMinutes = 5,
        effortLevel = EnergyLevel.LOW,
        priority = 8,
        instructions = "Work through a single stack of mail or documents for five minutes: recycle junk immediately, file reference sheets, and keep active papers in one folder."
    ),
    CleaningTask(
        id = "off_06",
        title = "Dust keyboard, mouse & monitor screen gently",
        applicableRooms = setOf(RoomType.HOME_OFFICE),
        category = TaskCategory.SANITATION,
        durationMinutes = 3,
        effortLevel = EnergyLevel.LOW,
        priority = 7,
        instructions = "Use a dry, soft microfiber cloth on the screen and gently shake or brush crumbs from the keyboard while devices are sleeping or off."
    ),
    CleaningTask(
        id = "off_07",
        title = "Tame visible desk cables & chargers",
        applicableRooms = setOf(RoomType.HOME_OFFICE),
        category = TaskCategory.ORGANIZATION,
        durationMinutes = 4,
        effortLevel = EnergyLevel.MODERATE,
        priority = 7,
        instructions = "Untangle active laptop and phone cords, coil unused cables into a drawer, and route active wires neatly behind the desk edge."
    ),
    CleaningTask(
        id = "off_08",
        title = "Clear under-desk area & floor cables",
        applicableRooms = setOf(RoomType.HOME_OFFICE),
        category = TaskCategory.SURFACE_TIDY,
        durationMinutes = 3,
        effortLevel = EnergyLevel.MODERATE,
        priority = 7,
        instructions = "Remove stray shipping boxes, bags, and shoes from beneath the desk so your chair rolls smoothly and floor space is visible."
    ),
    CleaningTask(
        id = "off_09",
        title = "Declutter stationery cup & top desk drawer",
        applicableRooms = setOf(RoomType.HOME_OFFICE),
        category = TaskCategory.DECLUTTER,
        durationMinutes = 4,
        effortLevel = EnergyLevel.LOW,
        priority = 6,
        instructions = "Test pens quickly and recycle dried markers, broken clips, and duplicate notebooks so only working tools stay in reach."
    ),
    CleaningTask(
        id = "off_10",
        title = "Align notebooks, reference books & chair",
        applicableRooms = setOf(RoomType.HOME_OFFICE),
        category = TaskCategory.ORGANIZATION,
        durationMinutes = 2,
        effortLevel = EnergyLevel.LOW,
        priority = 7,
        instructions = "Stack active notebooks squarely, return reference books to the shelf, and push the office chair cleanly into place."
    ),
    CleaningTask(
        id = "off_11",
        title = "Sweep or vacuum office floor",
        applicableRooms = setOf(RoomType.HOME_OFFICE),
        category = TaskCategory.FLOOR_AND_AIR,
        durationMinutes = 4,
        effortLevel = EnergyLevel.HIGH,
        priority = 6,
        dependsOnIds = listOf("off_08"),
        instructions = "Vacuum or sweep around the desk mat, chair castors, and bookcase perimeter, taking care around cords."
    ),
    CleaningTask(
        id = "off_12",
        title = "Clear one shelf or filing basket",
        applicableRooms = setOf(RoomType.HOME_OFFICE),
        category = TaskCategory.DECLUTTER,
        durationMinutes = 5,
        effortLevel = EnergyLevel.MODERATE,
        priority = 5,
        instructions = "Empty one small inbox tray or shelf compartment, discard obsolete paperwork, and leave breathing room for incoming items."
    ),
    CleaningTask(
        id = "off_13",
        title = "Wipe chair armrests, desk lamp & door handle",
        applicableRooms = setOf(RoomType.HOME_OFFICE),
        category = TaskCategory.SANITATION,
        durationMinutes = 2,
        effortLevel = EnergyLevel.LOW,
        priority = 6,
        instructions = "Refresh high-touch armrests, lamp shade, and door hardware with a lightly dampened microfiber cloth."
    ),
    CleaningTask(
        id = "off_14",
        title = "Reset your tomorrow-morning work zone",
        applicableRooms = setOf(RoomType.HOME_OFFICE),
        category = TaskCategory.ORGANIZATION,
        durationMinutes = 2,
        effortLevel = EnergyLevel.LOW,
        priority = 8,
        instructions = "Close finished tabs or notebooks, place tomorrow's single top notebook and pen squarely in the center, and plug in devices that need charging."
    ),
    CleaningTask(
        id = "off_15",
        title = "Break down & recycle cardboard shipping boxes",
        applicableRooms = setOf(RoomType.HOME_OFFICE),
        category = TaskCategory.TRASH_AND_CLEAR,
        durationMinutes = 3,
        effortLevel = EnergyLevel.MODERATE,
        priority = 7,
        instructions = "Flatten empty delivery boxes, peel off personal shipping labels if desired, and stack them cleanly by the recycling area."
    ),
    CleaningTask(
        id = "off_16",
        title = "Dust window blinds & refresh office airflow",
        applicableRooms = setOf(RoomType.HOME_OFFICE),
        category = TaskCategory.FLOOR_AND_AIR,
        durationMinutes = 3,
        effortLevel = EnergyLevel.MODERATE,
        priority = 5,
        instructions = "Swipe dust off the window ledge with a dry microfiber cloth and adjust blinds to welcome natural light."
    ),

    // ================= CUSTOM SPACE (16 tasks) =================
    CleaningTask(
        id = "cus_01",
        title = "Collect visible trash & empty packaging",
        applicableRooms = setOf(RoomType.CUSTOM_SPACE),
        category = TaskCategory.TRASH_AND_CLEAR,
        durationMinutes = 2,
        effortLevel = EnergyLevel.LOW,
        priority = 10,
        instructions = "Walk the space with a small trash bag and remove obvious wrappers, scraps, broken items, and recycling first."
    ),
    CleaningTask(
        id = "cus_02",
        title = "Gather cups, dishes, or laundry to their home rooms",
        applicableRooms = setOf(RoomType.CUSTOM_SPACE),
        category = TaskCategory.DISHES_AND_FOOD,
        durationMinutes = 2,
        effortLevel = EnergyLevel.LOW,
        priority = 9,
        instructions = "Collect any stray mugs, bottles, towels, or clothing items and drop them off in the kitchen or laundry hamper."
    ),
    CleaningTask(
        id = "cus_03",
        title = "Clear main horizontal surfaces",
        applicableRooms = setOf(RoomType.CUSTOM_SPACE),
        category = TaskCategory.SURFACE_TIDY,
        durationMinutes = 3,
        effortLevel = EnergyLevel.LOW,
        priority = 10,
        instructions = "Remove misplaced items from the primary table, shelf, or counter in this space so at least two-thirds of the surface is clear."
    ),
    CleaningTask(
        id = "cus_04",
        title = "Corral out-of-place items in one carry basket",
        applicableRooms = setOf(RoomType.CUSTOM_SPACE),
        category = TaskCategory.SURFACE_TIDY,
        durationMinutes = 3,
        effortLevel = EnergyLevel.LOW,
        priority = 9,
        instructions = "Place everything that belongs in another room into a single basket or tote so you stay focused without wandering away."
    ),
    CleaningTask(
        id = "cus_05",
        title = "Wipe primary flat surfaces",
        applicableRooms = setOf(RoomType.CUSTOM_SPACE),
        category = TaskCategory.SANITATION,
        durationMinutes = 3,
        effortLevel = EnergyLevel.LOW,
        priority = 8,
        dependsOnIds = listOf("cus_03"),
        instructions = "Wipe cleared shelves, ledges, or tables with a lightly dampened microfiber cloth and mild soap if appropriate for the finish.",
        safetyNote = "Stick to plain water or one gentle surface-safe cleaner; never mix cleaning chemicals."
    ),
    CleaningTask(
        id = "cus_06",
        title = "Group everyday essentials into neat zones",
        applicableRooms = setOf(RoomType.CUSTOM_SPACE),
        category = TaskCategory.ORGANIZATION,
        durationMinutes = 4,
        effortLevel = EnergyLevel.LOW,
        priority = 8,
        instructions = "Cluster like items together—tools with tools, seasonal gear together, or daily items in a front tray—so everything is visible at a glance."
    ),
    CleaningTask(
        id = "cus_07",
        title = "Clear floor pathways & corners",
        applicableRooms = setOf(RoomType.CUSTOM_SPACE),
        category = TaskCategory.SURFACE_TIDY,
        durationMinutes = 3,
        effortLevel = EnergyLevel.MODERATE,
        priority = 8,
        instructions = "Lift bags, shoes, boxes, or stray gear off walking lanes and align larger containers cleanly along one wall."
    ),
    CleaningTask(
        id = "cus_08",
        title = "Declutter one single shelf, bin, or drawer",
        applicableRooms = setOf(RoomType.CUSTOM_SPACE),
        category = TaskCategory.DECLUTTER,
        durationMinutes = 5,
        effortLevel = EnergyLevel.LOW,
        priority = 7,
        instructions = "Choose one bounded container, pull out clearly expired, duplicate, or unused items into a release bag, and restack the keepers neatly."
    ),
    CleaningTask(
        id = "cus_09",
        title = "Quick-edit five unused items for donation or release",
        applicableRooms = setOf(RoomType.CUSTOM_SPACE),
        category = TaskCategory.DECLUTTER,
        durationMinutes = 4,
        effortLevel = EnergyLevel.LOW,
        priority = 6,
        instructions = "Scan eye-level shelves and pick up to five items you no longer need; place them immediately into a donation or recycling bag."
    ),
    CleaningTask(
        id = "cus_10",
        title = "Dust ledges, hooks, frames & storage lids",
        applicableRooms = setOf(RoomType.CUSTOM_SPACE),
        category = TaskCategory.SANITATION,
        durationMinutes = 3,
        effortLevel = EnergyLevel.MODERATE,
        priority = 6,
        instructions = "Run a dry microfiber cloth from top to bottom along shelf edges, hooks, and storage tops."
    ),
    CleaningTask(
        id = "cus_11",
        title = "Sweep or vacuum space floor",
        applicableRooms = setOf(RoomType.CUSTOM_SPACE),
        category = TaskCategory.FLOOR_AND_AIR,
        durationMinutes = 4,
        effortLevel = EnergyLevel.HIGH,
        priority = 7,
        dependsOnIds = listOf("cus_07"),
        instructions = "Sweep or vacuum open floor areas, corners, and entry thresholds to remove dust and tracked-in grit."
    ),
    CleaningTask(
        id = "cus_12",
        title = "Fold, hang, or align textiles & soft goods",
        applicableRooms = setOf(RoomType.CUSTOM_SPACE),
        category = TaskCategory.TEXTILES,
        durationMinutes = 3,
        effortLevel = EnergyLevel.LOW,
        priority = 7,
        instructions = "Hang coats, bags, or aprons straight on hooks, fold reusable totes flat, and shake out any small mats."
    ),
    CleaningTask(
        id = "cus_13",
        title = "Wipe door handles, switches & high-touch rails",
        applicableRooms = setOf(RoomType.CUSTOM_SPACE),
        category = TaskCategory.SANITATION,
        durationMinutes = 2,
        effortLevel = EnergyLevel.LOW,
        priority = 6,
        instructions = "Lightly wipe doorknobs, cabinet pulls, and light switches with a barely damp clean cloth."
    ),
    CleaningTask(
        id = "cus_14",
        title = "Flatten cardboard & clear recycling pile",
        applicableRooms = setOf(RoomType.CUSTOM_SPACE),
        category = TaskCategory.TRASH_AND_CLEAR,
        durationMinutes = 3,
        effortLevel = EnergyLevel.MODERATE,
        priority = 7,
        instructions = "Collapse empty boxes, bundle paper recycling together, and stage it neatly by the exit."
    ),
    CleaningTask(
        id = "cus_15",
        title = "Label or front-face storage baskets",
        applicableRooms = setOf(RoomType.CUSTOM_SPACE),
        category = TaskCategory.ORGANIZATION,
        durationMinutes = 4,
        effortLevel = EnergyLevel.MODERATE,
        priority = 5,
        instructions = "Turn storage bins with handles facing outward and place the most frequently used items at easy reach height."
    ),
    CleaningTask(
        id = "cus_16",
        title = "Deliver carry-basket items & do a 60-second visual scan",
        applicableRooms = setOf(RoomType.CUSTOM_SPACE),
        category = TaskCategory.FLOOR_AND_AIR,
        durationMinutes = 2,
        effortLevel = EnergyLevel.LOW,
        priority = 8,
        instructions = "Drop off any basketed items in their home rooms, adjust lighting or air circulation, and pause for a moment to appreciate the calmer space."
    )
)
