package com.example.data.content

import com.example.R
import com.example.model.Chapter
import com.example.model.ChapterSection
import com.example.model.EnergyLevel
import com.example.model.QuickResetPreset
import com.example.model.ResetGoal
import com.example.model.RoomType
import com.example.model.SpaceCondition

internal val bookChaptersPartOne: List<Chapter> = listOf(
    Chapter(
        id = 1,
        numberLabel = "CHAPTER 01",
        title = "When Your Home Feels Overwhelming",
        subtitle = "Why mess feels heavier than the objects themselves—and how to quiet the noise.",
        readMinutes = 4,
        illustrationRes = R.drawable.img_chapter_calm_1796490948055,
        botanicalCaption = "Fig. 01 — Stillness begins before everything is finished.",
        introduction = "Standing in the doorway of a cluttered room often produces an immediate sense of paralysis. You are not simply looking at mugs, mail, and folded laundry; you are looking at dozens of unresolved micro-decisions competing for your attention all at once.",
        sections = listOf(
            ChapterSection(
                heading = "The Hidden Weight of Visual Decisions",
                paragraphs = listOf(
                    "Every unplaced object carries a tiny silent prompt: Where does this belong? Should I wash it now? Do I still need it? When a room holds forty misplaced items, your brain quietly opens forty unfinished tabs at the same moment.",
                    "Overwhelm rarely comes from laziness or a lack of standards. More often, it is a bandwidth mismatch. After a full day of work, errands, caregiving, or study, your decision-making capacity is already near empty. Asking an exhausted mind to design a whole-house cleanup plan from scratch almost always ends in avoidance."
                ),
                practicalExampleTitle = "Everyday Example: The Entryway Drop Zone",
                practicalExampleBody = "Think of a console table covered in keys, unopened letters, a delivery box, and sunglasses. Rather than treating the whole entryway as a single daunting chore, noticing that there are only three categories—trash, recycling, and keep-nearby—instantly cuts the mental load in half."
            ),
            ChapterSection(
                heading = "Why Big Cleaning Plans Stall",
                paragraphs = listOf(
                    "When a home feels behind, the instinct is to wait for a wide-open Saturday morning to tackle everything at once. Yet waiting for ideal time and peak energy turns ordinary upkeep into an intimidating all-day event.",
                    "Instead of treating tidying as a dramatic overhaul, treat it as lowering visual friction. Clearing one horizontal surface or gathering visible trash changes how a room feels within minutes, creating immediate breathing room."
                ),
                techniqueBullets = listOf(
                    "Shrink the visual field: pick a single boundary such as one countertop, one nightstand, or the coffee table.",
                    "Separate noticing from fixing: choose one category—like trash or dishes—so you make the same simple decision repeatedly.",
                    "Stop treating overwhelm as a character flaw; treat it as a signal that the next step needs to be smaller."
                )
            ),
            ChapterSection(
                heading = "Choosing Calm Before Completion",
                paragraphs = listOf(
                    "A reset does not require emptying every closet or scrubbing every baseboard. Its real job is to return a space to baseline usability so you can cook, rest, or focus without friction.",
                    "Once you experience how much lighter a room feels after five focused minutes, task initiation stops feeling like climbing a wall and starts feeling like opening a window."
                )
            )
        ),
        keyTakeaway = "Household overwhelm is usually decision fatigue, not a personal failing. Narrowing your focus to one clear boundary restores momentum faster than waiting for a whole free day.",
        smallActionTitle = "Clear One Single Surface",
        smallActionDescription = "Pick the surface you look at most right now—a coffee table, desk, or bedside stand—and remove only trash and stray cups for five minutes.",
        smallActionPreset = QuickResetPreset(
            room = RoomType.LIVING_ROOM,
            durationMinutes = 5,
            energy = EnergyLevel.LOW,
            condition = SpaceCondition.MODERATE_MESS,
            goal = ResetGoal.QUICK_TIDY
        )
    ),
    Chapter(
        id = 2,
        numberLabel = "CHAPTER 02",
        title = "Progress Over Perfection",
        subtitle = "Trading all-or-nothing housekeeping for a gentler, sustainable rhythm.",
        readMinutes = 4,
        illustrationRes = R.drawable.img_chapter_order_1796490950654,
        botanicalCaption = "Fig. 02 — A lived-in room needs function, not showroom stillness.",
        introduction = "Magazine photographs freeze rooms in an artificial pause where nobody cooks breakfast, kicks off shoes, or leaves a book open beside a mug. Measuring your real home against static perfection guarantees frustration.",
        sections = listOf(
            ChapterSection(
                heading = "The All-or-Nothing Trap",
                paragraphs = listOf(
                    "Perfectionism disguises itself as high standards, yet in practice it stops more cleaning sessions than mess ever does. If wiping the kitchen counter feels pointless unless you also scrub the oven, organize the pantry, and mop the floor, you will understandably walk away from all of it.",
                    "Partial completion is not failure—it is the actual engine of a manageable home. Loading half the dishes still leaves you with half as many dishes. Folding one basket of clothes still gives you clean shirts tomorrow morning."
                ),
                practicalExampleTitle = "Everyday Example: The 70% Kitchen Close",
                practicalExampleBody = "On a tiring Tuesday evening, leaving the pots neatly stacked near a clear sink while wiping the main prep counter and emptying the trash gives you a calm space for morning coffee—even if the dishwasher waits until tomorrow."
            ),
            ChapterSection(
                heading = "Designing a Good-Enough Baseline",
                paragraphs = listOf(
                    "Every room benefits from a realistic baseline: the simplest state in which the room supports your daily life comfortably. Notice how little a room actually needs to feel calm.",
                    "A bedroom feels restful when the bed is pulled smooth, the floor is walkable, and the nightstand holds only essentials—even if the closet drawers are imperfect."
                ),
                techniqueBullets = listOf(
                    "Define each room's 3-item baseline (for example: clear sink, clear main counter, dry dish towel).",
                    "Replace 'I should finish the whole room' with 'I will leave this room 20% calmer than I found it.'",
                    "Drop punitive streaks: missing a day simply means you resume gently on the next one."
                )
            ),
            ChapterSection(
                heading = "Letting Care Replace Criticism",
                paragraphs = listOf(
                    "Self-criticism drains the very energy you need to care for your environment. Shifting your internal framing from 'I have to fix this mess' to 'I am preparing a comfortable space for my future self' changes tidying from punishment into quiet hospitality."
                )
            )
        ),
        keyTakeaway = "A home is a living workspace, not a museum. Consistently leaving a room slightly calmer than you found it outperforms occasional bursts of exhaustive perfection.",
        smallActionTitle = "Try a 10-Minute Good-Enough Reset",
        smallActionDescription = "Choose one room and aim only for its visual baseline—clear paths and one main surface—then stop cleanly when the timer ends.",
        smallActionPreset = QuickResetPreset(
            room = RoomType.KITCHEN,
            durationMinutes = 10,
            energy = EnergyLevel.MODERATE,
            condition = SpaceCondition.MODERATE_MESS,
            goal = ResetGoal.GENERAL_RESET
        )
    ),
    Chapter(
        id = 3,
        numberLabel = "CHAPTER 03",
        title = "The Small-Step Reset",
        subtitle = "How brief, bounded sessions dissolve resistance and build quiet momentum.",
        readMinutes = 4,
        illustrationRes = R.drawable.img_chapter_calm_1796490948055,
        botanicalCaption = "Fig. 03 — Five honest minutes carry more power than an unplanned hour.",
        introduction = "Starting is almost always the hardest sixty seconds of any household task. Once your hands are moving on one concrete step, mental resistance softens dramatically—especially when the finish line is already visible.",
        sections = listOf(
            ChapterSection(
                heading = "Why Short Time Containers Work",
                paragraphs = listOf(
                    "Open-ended chores feel endless. Telling yourself to 'clean the living room' offers no finish line, so your mind braces for an indefinite drain of energy. Setting a brief container—five, ten, or fifteen minutes—makes the commitment safe and predictable.",
                    "Short resets work because they remove negotiation. You are not committing to transform your entire apartment; you are simply agreeing to take three or four specific steps for ten minutes, after which you have full permission to stop."
                ),
                practicalExampleTitle = "Everyday Example: The Kettle-Boil Reset",
                practicalExampleBody = "While waiting three minutes for water to boil or coffee to brew, put away dry dishes from the rack or toss expired condiments from one fridge shelf. Tying a micro-reset to an existing pause requires almost zero willpower."
            ),
            ChapterSection(
                heading = "The Sequence That Keeps You Moving",
                paragraphs = listOf(
                    "Random tidying burns time because you bounce from corner to corner carrying single items. A repeatable mini-sequence removes guesswork so your hands stay in flow.",
                    "Start with items that require zero storage decisions—trash first, then dishes and laundry—before touching miscellaneous objects or wiping surfaces."
                ),
                techniqueBullets = listOf(
                    "Step 1: Collect obvious trash with a bag in hand (no sorting yet).",
                    "Step 2: Gather dishes, mugs, and laundry into one staging spot.",
                    "Step 3: Return obvious out-of-place items that already have a clear home.",
                    "Step 4: Wipe the single highest-visibility surface with a damp microfiber cloth."
                )
            ),
            ChapterSection(
                heading = "Stopping on Purpose",
                paragraphs = listOf(
                    "When your timer finishes, honor the boundary if you feel tired. Stopping while the experience still feels manageable teaches your brain that resetting your space is safe, light, and repeatable tomorrow."
                )
            )
        ),
        keyTakeaway = "Time-boxed sessions eliminate the dread of endless chores. Following a simple order—trash, dishes, textiles, then surfaces—lets you start in seconds without planning.",
        smallActionTitle = "Run a 5-Minute Spark Reset",
        smallActionDescription = "Set a five-minute window and follow just two to three sequenced steps in your most-used room to experience frictionless momentum.",
        smallActionPreset = QuickResetPreset(
            room = RoomType.LIVING_ROOM,
            durationMinutes = 5,
            energy = EnergyLevel.LOW,
            condition = SpaceCondition.LIGHT_CLUTTER,
            goal = ResetGoal.QUICK_TIDY
        )
    ),
    Chapter(
        id = 4,
        numberLabel = "CHAPTER 04",
        title = "Declutter Without Decision Fatigue",
        subtitle = "A calm, practical sorting method that protects your mental energy.",
        readMinutes = 5,
        illustrationRes = R.drawable.img_chapter_order_1796490950654,
        botanicalCaption = "Fig. 04 — Fewer objects mean fewer daily decisions.",
        introduction = "Most decluttering guides advise pulling everything out of a closet onto the floor at once. For busy people or low-energy afternoons, creating a giant pile often backfires—leaving you exhausted in the middle of a bigger mess than when you began.",
        sections = listOf(
            ChapterSection(
                heading = "Work Inside Small Containers, Never Whole Rooms",
                paragraphs = listOf(
                    "Decluttering succeeds when you limit the scope to one drawer, one shelf, one nightstand, or one handbag at a time. A single drawer takes ten minutes to sort and leaves you with a visible, finished result before fatigue sets in.",
                    "You never need to dump a whole wardrobe onto the bed to make meaningful progress. Removing five worn-out items from one shelf reduces friction every morning."
                ),
                practicalExampleTitle = "Everyday Example: The Single-Drawer Reset",
                practicalExampleBody = "Open your bathroom vanity drawer and set a ten-minute timer. Pull out only clearly expired products, dried-out pens, empty travel bottles, and hotel samples you never use. Wipe the liner, place daily essentials toward the front, and close the drawer—done."
            ),
            ChapterSection(
                heading = "The Four-Zone Calm Sort",
                paragraphs = listOf(
                    "Keep sorting choices simple so you do not stall over edge cases. Place two bags or baskets beside you before you touch a single item so decisions leave your hands immediately.",
                    "Notice the fourth category: the 'Decide Later' box. Giving sentimental or uncertain items a temporary, dated holding box keeps one tricky object from derailing your entire session."
                ),
                techniqueBullets = listOf(
                    "Keep Here: Items you actually use in this exact room, returned neatly.",
                    "Relocate Basket: Useful items that belong in another room—carry them once at the end.",
                    "Release Bag: Broken, expired, duplicate, or unused items for trash, recycling, or donation.",
                    "Pause Box: Unsure items tucked out of sight for 30 days; if unmissed, release without guilt."
                )
            ),
            ChapterSection(
                heading = "Three Gentle Questions for Tough Items",
                paragraphs = listOf(
                    "When an object makes you hesitate, avoid over-analyzing what it originally cost. Ask instead: Have I reached for this in the last year? Does it fit my life as it is right now? Would I happily make room for it today?",
                    "If keeping an item steals space from things you genuinely use and enjoy, letting it go is an act of care for your present self."
                )
            )
        ),
        keyTakeaway = "Declutter one drawer or shelf at a time rather than emptying whole rooms. Use a Pause Box for uncertain items so hard decisions never stall easy progress.",
        smallActionTitle = "Declutter One Micro-Zone",
        smallActionDescription = "Spend ten minutes sorting one small zone—a desk drawer, bathroom counter, or bedside shelf—removing only clear duplicates and trash.",
        smallActionPreset = QuickResetPreset(
            room = RoomType.HOME_OFFICE,
            durationMinutes = 10,
            energy = EnergyLevel.MODERATE,
            condition = SpaceCondition.MODERATE_MESS,
            goal = ResetGoal.DECLUTTERING
        )
    )
)
