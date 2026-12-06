package com.example.data.content

import com.example.R
import com.example.model.Chapter
import com.example.model.ChapterSection
import com.example.model.EnergyLevel
import com.example.model.QuickResetPreset
import com.example.model.ResetGoal
import com.example.model.RoomType
import com.example.model.SpaceCondition

internal val bookChaptersPartTwo: List<Chapter> = listOf(
    Chapter(
        id = 5,
        numberLabel = "CHAPTER 05",
        title = "Reset Room by Room",
        subtitle = "Reliable, top-to-bottom cleaning sequences tailored to every core living space.",
        readMinutes = 5,
        illustrationRes = R.drawable.img_chapter_order_1796490950654,
        botanicalCaption = "Fig. 05 — A dependable order turns cleaning into quiet muscle memory.",
        introduction = "Every room collects a different rhythm of daily clutter. Knowing the highest-impact sequence for bedrooms, kitchens, bathrooms, and living areas removes hesitation and guarantees visible calm in minutes.",
        sections = listOf(
            ChapterSection(
                heading = "Bedroom & Living Room: Visual Calm First",
                paragraphs = listOf(
                    "Large visual anchors dominate how rested a room feels. In a bedroom, pulling the duvet smooth and clearing the floor instantly restores roughly half the room's visual stillness. In a living room, clearing the coffee table and folding throw blankets achieves the same shift.",
                    "Always clear before wiping and work top to bottom so dust falls onto floors you sweep or vacuum last."
                ),
                techniqueBullets = listOf(
                    "Bedroom order: Gather laundry & cups → Clear nightstand → Straighten bed → Clear floor path → Light dust or vacuum.",
                    "Living room order: Collect trash & mugs → Fold throws & plump pillows → Clear coffee table → Gather stray items in a basket → Quick floor sweep."
                )
            ),
            ChapterSection(
                heading = "Kitchen: Flow Around the Sink",
                paragraphs = listOf(
                    "A kitchen stops working the moment the sink and primary prep counter fill up. Begin by clearing trash and stacking dishes neatly to one side of the sink so water access is open.",
                    "Use mild dish soap and warm water on countertops and stovetops, and wipe crumbs toward one edge before sweeping the floor. Never mix household cleaning products—stick to one gentle, surface-appropriate cleaner at a time."
                ),
                practicalExampleTitle = "Everyday Example: The 12-Minute Kitchen Turnaround",
                practicalExampleBody = "Scrape and load plates (4 min), wipe the main counter and stovetop with warm soapy water (3 min), rinse the sink basin and hang a fresh towel (2 min), and sweep the floor perimeter (3 min). The entire kitchen feels ready to cook in again."
            ),
            ChapterSection(
                heading = "Bathroom: Freshness Without Scrubbing Marathons",
                paragraphs = listOf(
                    "Bathrooms respond beautifully to brief, frequent wipes rather than rare heavy scrubbing. Remove stray bottles from the counter, hang damp towels evenly, wipe the mirror with a slightly damp microfiber cloth, and clean the sink basin and faucet.",
                    "Keep ventilation running or crack a window briefly after cleaning so moisture clears cleanly. Use one mild bathroom cleaner at a time and always rinse surfaces as directed."
                )
            )
        ),
        keyTakeaway = "Work from largest visual anchors to finest details, and always clear surfaces before wiping and floors last. Safe, gentle single-product cleaning is faster and healthier.",
        smallActionTitle = "Run a Room-Specific Sequence",
        smallActionDescription = "Pick the room you will use next—kitchen, bathroom, or bedroom—and let Reset Studio sequence a 15-minute reset for you.",
        smallActionPreset = QuickResetPreset(
            room = RoomType.BATHROOM,
            durationMinutes = 15,
            energy = EnergyLevel.MODERATE,
            condition = SpaceCondition.MODERATE_MESS,
            goal = ResetGoal.CLEANING
        )
    ),
    Chapter(
        id = 6,
        numberLabel = "CHAPTER 06",
        title = "Low-Energy Cleaning",
        subtitle = "Compassionate, flexible care for tired evenings, sick days, and heavy weeks.",
        readMinutes = 4,
        illustrationRes = R.drawable.img_chapter_calm_1796490948055,
        botanicalCaption = "Fig. 06 — Meeting your real energy level keeps the habit alive.",
        introduction = "There will always be days when stress, poor sleep, illness, or long shifts leave you with almost nothing in the tank. A household system that only functions on high-energy weekends is fragile by design.",
        sections = listOf(
            ChapterSection(
                heading = "Matching Tasks to Your Actual Battery",
                paragraphs = listOf(
                    "Low-energy care focuses exclusively on comfort and hygiene essentials—things that prevent tomorrow from feeling harder. You do not need to scrub grout or reorganize bookshelves when you are exhausted.",
                    "Seated and single-spot tasks still count. Folding laundry on the couch, sorting mail at the table, or tossing trash from beside your bed all protect your space with minimal physical strain."
                ),
                practicalExampleTitle = "Everyday Example: The Three-Point Tired Evening",
                practicalExampleBody = "When energy is near zero, do only three things: place dirty dishes in the sink with warm water so food does not harden, toss visible wrappers into the bin, and clear a clear path beside your bed. Everything else can wait peacefully until morning."
            ),
            ChapterSection(
                heading = "Lowering Physical Friction",
                paragraphs = listOf(
                    "Make gentle days easier by reducing bending, lifting, and back-and-forth trips between rooms. Carry a single light tote or basket to gather misplaced items instead of making ten walks across the hallway.",
                    "Give yourself permission to run a five-minute low-energy session and stop immediately when it ends."
                ),
                techniqueBullets = listOf(
                    "Prioritize comfort first: fresh pillowcase, clear nightstand, warm water on stuck-on dishes.",
                    "Batch movement: use one basket for out-of-room items and leave delivery for tomorrow if needed.",
                    "Release guilt completely: resting restores the energy you need for later in the week."
                )
            )
        ),
        keyTakeaway = "Low-energy days deserve their own gentler routine. Protecting hygiene, clear paths, and tomorrow's comfort is enough—and stopping early is a wise choice, not quitting.",
        smallActionTitle = "Try a Gentle Low-Energy Reset",
        smallActionDescription = "Launch a five-minute Low-Energy session designed exclusively around light, low-strain comfort steps.",
        smallActionPreset = QuickResetPreset(
            room = RoomType.BEDROOM,
            durationMinutes = 5,
            energy = EnergyLevel.LOW,
            condition = SpaceCondition.LIGHT_CLUTTER,
            goal = ResetGoal.QUICK_TIDY
        )
    ),
    Chapter(
        id = 7,
        numberLabel = "CHAPTER 07",
        title = "Build a Home That Stays Manageable",
        subtitle = "Designing subtle environmental cues so tidiness takes less effort every day.",
        readMinutes = 5,
        illustrationRes = R.drawable.img_chapter_system_1796490951072,
        botanicalCaption = "Fig. 07 — Good storage meets your habits where they already happen.",
        introduction = "If clutter keeps gathering in the exact same corner every week, the problem is rarely willpower—it is usually a design clue. Your home is quietly showing you where a habit wants a home.",
        sections = listOf(
            ChapterSection(
                heading = "Place Storage Where Clutter Already Lands",
                paragraphs = listOf(
                    "Observe where jackets, mail, chargers, or towels naturally accumulate. Instead of fighting gravity, place a simple hook, shallow tray, or small hamper right at that friction point.",
                    "When putting something away takes one smooth motion instead of opening a latch, moving two boxes, and lifting a lid, you will do it almost automatically."
                ),
                practicalExampleTitle = "Everyday Example: The Chair of Almost-Clean Clothes",
                practicalExampleBody = "Almost every bedroom has a chair that collects worn-once sweaters and jeans. Adding two simple wall hooks or a dedicated woven basket beside the dresser gives 'wear-again' clothes an intentional home in two seconds."
            ),
            ChapterSection(
                heading = "The One-Touch & Surface Margin Habits",
                paragraphs = listOf(
                    "Aim to leave roughly a third of every open shelf and countertop intentionally empty. That breathing room makes daily wiping effortless and prevents a single stray item from making a space look crowded.",
                    "Keep a tiny 'reset caddy'—a microfiber cloth and one mild all-purpose spray—accessible in both the kitchen and bathroom so quick wipes never require hunting through a distant utility closet."
                ),
                techniqueBullets = listOf(
                    "Add small wastebaskets in every room where wrappers, tags, or tissues appear.",
                    "Store everyday tools within arm's reach of where they are actually used.",
                    "Anchor one brief 5-minute evening tidy to an existing cue like turning off the TV or brushing your teeth."
                )
            ),
            ChapterSection(
                heading = "Resetting Weekly Without Overload",
                paragraphs = listOf(
                    "Rather than letting chores snowball into a daunting Sunday marathon, sprinkle two or three short 15-minute resets across the week—kitchen on Wednesday, bathroom on Friday, linens on Sunday. Light, rhythmic care prevents heavy buildup altogether."
                )
            )
        ),
        keyTakeaway = "Make the tidy choice the easiest physical choice. Place trays, hooks, and cloths directly where clutter naturally lands so your space stays calm with minimal willpower.",
        smallActionTitle = "Reset Your Highest-Friction Surface",
        smallActionDescription = "Run a 15-minute General Reset in the room where clutter gathers fastest and leave one small catch-all tray in place.",
        smallActionPreset = QuickResetPreset(
            room = RoomType.LIVING_ROOM,
            durationMinutes = 15,
            energy = EnergyLevel.MODERATE,
            condition = SpaceCondition.MODERATE_MESS,
            goal = ResetGoal.GENERAL_RESET
        )
    ),
    Chapter(
        id = 8,
        numberLabel = "CHAPTER 08",
        title = "Your Personal Home Reset System",
        subtitle = "Bringing reading into lived daily calm with your own repeatable Reset Studio plan.",
        readMinutes = 4,
        illustrationRes = R.drawable.img_chapter_system_1796490951072,
        botanicalCaption = "Fig. 08 — A calm home is built in quiet, repeatable moments.",
        introduction = "You now have every principle behind a peaceful, manageable home: shrink the boundary, choose progress over perfection, match your real energy, sequence your steps, and design storage around real life. Now it is time to make the system yours.",
        sections = listOf(
            ChapterSection(
                heading = "The Four-Step Reset Loop",
                paragraphs = listOf(
                    "Whenever a space begins to feel noisy, you do not need to invent a plan from memory. Follow a simple four-step loop: Notice one room, check your real time and energy, run a short focused session, and stop with kindness.",
                    "Over a few weeks, saving two or three favorite plans—such as a 10-minute Kitchen Close or a 5-minute Low-Energy Bedroom Tidy—turns calm upkeep into an effortless reflex."
                ),
                techniqueBullets = listOf(
                    "Morning 5-Minute Anchor: Clear one surface or open blinds and smooth the bed.",
                    "Midweek 10-Minute Focus: Refresh kitchen counters, sink, or workspace desk.",
                    "Weekend 20-Minute Renewal: Deeper tidy, linens refresh, or one-drawer declutter."
                )
            ),
            ChapterSection(
                heading = "Transitioning Directly Into Reset Studio",
                paragraphs = listOf(
                    "Reset Studio translates every principle from this book into an immediate, personalized checklist. Tell it your room, time budget, energy level, current space condition, and goal—and it builds a safe, realistic sequence that always fits your clock.",
                    "If a task does not fit the moment, skip or replace it freely. Save plans that feel effortless, revisit your favorite chapters whenever you need a grounding reminder, and remember: a calm home starts with one small action."
                ),
                practicalExampleTitle = "Your First Personal Plan",
                practicalExampleBody = "Tap below to enter Reset Studio right now. Start with just 10 minutes in whichever room will bring you the greatest relief today, and save the plan if it works well for your routine."
            )
        ),
        keyTakeaway = "Sustainable calm comes from a lightweight personal loop: check your real time and energy, take a few sequenced steps in Reset Studio, and celebrate showing up without pressure.",
        smallActionTitle = "Enter Reset Studio & Build Your Plan",
        smallActionDescription = "Move seamlessly from reading into action by generating your personalized 10-minute reset plan right now.",
        smallActionPreset = QuickResetPreset(
            room = RoomType.LIVING_ROOM,
            durationMinutes = 10,
            energy = EnergyLevel.MODERATE,
            condition = SpaceCondition.MODERATE_MESS,
            goal = ResetGoal.GENERAL_RESET
        )
    )
)
