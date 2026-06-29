package com.example.data.model

data class FirstAidGuide(
    val title: String,
    val icon: String, // Material Icon name
    val category: String,
    val symptoms: List<String>,
    val steps: List<String>,
    val warnings: List<String>
)

object FirstAidLibrary {
    val guides = listOf(
        FirstAidGuide(
            title = "Cardiopulmonary Resuscitation (CPR)",
            icon = "Favorite",
            category = "Critical Care",
            symptoms = listOf("No breathing", "No pulse", "Unresponsiveness"),
            steps = listOf(
                "Ensure the scene is safe for you and the victim.",
                "Tap the victim's shoulder and shout, 'Are you okay?' to check for responsiveness.",
                "If unresponsive, shout for help and dial emergency services immediately.",
                "Place the heel of one hand in the center of the chest, and the other hand on top, interlocking fingers.",
                "Compress the chest hard and fast (100–120 compressions per minute), at least 2 inches deep.",
                "Allow the chest to rise completely between compressions.",
                "If trained, give 2 rescue breaths after every 30 compressions. Otherwise, perform hands-only CPR."
            ),
            warnings = listOf(
                "Do not interrupt compressions for more than 10 seconds.",
                "Avoid giving rescue breaths if you are not trained or feel unsafe doing so."
            )
        ),
        FirstAidGuide(
            title = "Heart Attack",
            icon = "Healing",
            category = "Cardiovascular",
            symptoms = listOf("Chest pain or pressure", "Pain radiating to jaw, neck, or arm", "Shortness of breath", "Sweating and nausea"),
            steps = listOf(
                "Have the person sit down, rest, and try to remain calm.",
                "Call emergency services immediately. Do not wait to see if symptoms pass.",
                "Ask if they have prescribed Nitroglycerin, and help them take it.",
                "If they are not allergic, have them chew and swallow one adult aspirin (325mg) or 2-4 low-dose baby aspirins.",
                "Loosen tight clothing around the neck and waist.",
                "Monitor breathing and responsiveness closely. Be ready to perform CPR if they collapse."
            ),
            warnings = listOf(
                "Do not leave the person alone.",
                "Do not give aspirin if the patient is allergic or has been told by a doctor not to take it."
            )
        ),
        FirstAidGuide(
            title = "Stroke",
            icon = "Psychology",
            category = "Neurological",
            symptoms = listOf("Face drooping", "Arm weakness", "Speech difficulty", "Sudden confusion or loss of balance"),
            steps = listOf(
                "Use the F.A.S.T. method to evaluate: \n- FACE: Ask them to smile. Does one side droop? \n- ARM: Ask them to raise both arms. Does one drift downward? \n- SPEECH: Ask them to repeat a simple phrase. Is speech slurred? \n- TIME: If any symptom is present, call emergency services immediately.",
                "Note the exact time symptoms first appeared. This is critical for medical treatment.",
                "Keep the person lying down on their side with head slightly elevated if they are responsive.",
                "Loosen restrictive clothing.",
                "Do not give them any food, drink, or medication (even aspirin), as they may have difficulty swallowing."
            ),
            warnings = listOf(
                "Do not wait to see if symptoms improve. Time lost is brain lost.",
                "Do not give aspirin, as some strokes are caused by brain bleeding and aspirin will make it worse."
            )
        ),
        FirstAidGuide(
            title = "Burns",
            icon = "LocalFireDepartment",
            category = "Wounds & Skin",
            symptoms = listOf("Redness", "Swelling", "Blisters", "Charred skin"),
            steps = listOf(
                "Immediately stop the burning process by removing the heat source.",
                "Cool the burn area under cool (not cold) running water for 10 to 20 minutes.",
                "Remove rings, watches, or restrictive clothing gently before the area starts to swell.",
                "Cover the burn loosely with a clean, sterile, non-stick dressing or plastic wrap.",
                "Elevate the burned limb above heart level if possible.",
                "Take over-the-counter pain relievers if needed."
            ),
            warnings = listOf(
                "Do not use ice, ice water, butter, oil, or ointments on severe burns.",
                "Do not peel off skin or pop blisters, as this increases the risk of infection."
            )
        ),
        FirstAidGuide(
            title = "Severe Bleeding",
            icon = "Opacity",
            category = "Wounds & Skin",
            symptoms = listOf("Spurting blood", "Rapid blood loss", "Weakness", "Pale skin"),
            steps = listOf(
                "Apply direct pressure to the wound with a clean cloth, sterile bandage, or your hand.",
                "Maintain firm, continuous pressure. Do not lift the cloth to check if bleeding has stopped.",
                "If blood seeps through, add another cloth or bandage on top. Do not remove the original.",
                "Elevate the wounded limb above the level of the heart if there is no suspected fracture.",
                "Have the person lie down to prevent shock, keeping them warm.",
                "If bleeding is life-threatening on a limb and direct pressure fails, apply a tourniquet 2-3 inches above the wound."
            ),
            warnings = listOf(
                "Do not wash a severe wound, as this can disrupt clotting.",
                "Do not remove embedded objects; apply pressure around the object instead."
            )
        ),
        FirstAidGuide(
            title = "Fractures & Breaks",
            icon = "PersonalInjury",
            category = "Orthopedic",
            symptoms = listOf("Deformity or unnatural angle", "Severe pain", "Inability to move", "Swelling or bruising"),
            steps = listOf(
                "Stop any bleeding by applying direct pressure with a clean dressing.",
                "Immobilize the injured area. Do not try to realign the bone or push a protruding bone back in.",
                "Apply a splint to the joints above and below the fracture to restrict movement. Use rolled newspapers, boards, or folded blankets.",
                "Apply an ice pack wrapped in a cloth to reduce swelling and ease pain.",
                "Elevate the injured limb gently if possible.",
                "Treat for shock: lay the person down, raise feet slightly (unless leg is fractured), and keep warm."
            ),
            warnings = listOf(
                "Do not move the person if a spinal, neck, or pelvic fracture is suspected.",
                "Do not apply ice directly to the skin."
            )
        ),
        FirstAidGuide(
            title = "Choking (Heimlich)",
            icon = "Warning",
            category = "Critical Care",
            symptoms = listOf("Inability to talk, cry, or cough", "Clutching the throat", "Turning blue", "Panic"),
            steps = listOf(
                "Ask, 'Are you choking? Can you speak?'",
                "If they can cough forcefully or speak, encourage them to keep coughing.",
                "If they cannot speak, stand behind them and lean them forward.",
                "Give 5 sharp blows between their shoulder blades with the heel of your hand.",
                "If the blockage remains, wrap your arms around their waist. Make a fist and place it slightly above their navel.",
                "Grasp the fist with your other hand and press into their abdomen with quick, upward thrusts.",
                "Alternate 5 back blows and 5 abdominal thrusts until the object is expelled or they lose consciousness.",
                "If they become unresponsive, start CPR immediately."
            ),
            warnings = listOf(
                "Do not perform abdominal thrusts on infants under 1 year old (use back blows and chest thrusts instead).",
                "Seek medical evaluation even if the object is successfully expelled."
            )
        ),
        FirstAidGuide(
            title = "Snake Bite",
            icon = "BugReport",
            category = "Envenomation",
            symptoms = listOf("Fang marks", "Sharp pain and burning", "Swelling and discoloration", "Dizziness or rapid pulse"),
            steps = listOf(
                "Move the victim out of the snake's striking distance.",
                "Keep the victim calm, still, and reassured, as movement accelerates venom absorption.",
                "Immobilize the bitten limb using a splint and keep it at or slightly below heart level.",
                "Remove any rings, bracelets, or tight clothing near the bite before swelling starts.",
                "Clean the wound gently with soap and water.",
                "Call emergency services immediately to secure anti-venom."
            ),
            warnings = listOf(
                "Do not cut the wound or try to suck out venom.",
                "Do not apply a tourniquet, ice, or electrical shock.",
                "Do not try to capture the snake, but try to note its color and shape."
            )
        ),
        FirstAidGuide(
            title = "Electric Shock",
            icon = "Bolt",
            category = "Environmental",
            symptoms = listOf("Burns", "Loss of consciousness", "Muscle spasms", "Unregular pulse"),
            steps = listOf(
                "Do not touch the victim if they are still in contact with the electrical current.",
                "Turn off the power source immediately. If unable, use a dry, non-conductive object (wooden broom, plastic chair) to push the victim away.",
                "Once safe, check the victim's responsiveness and breathing.",
                "Call emergency services immediately.",
                "If not breathing, start CPR and use an AED if available.",
                "Treat any visible burns with clean, cool dressing."
            ),
            warnings = listOf(
                "Do not get near high-voltage wires until power is confirmed off.",
                "Do not move the victim unless they are in immediate physical danger."
            )
        ),
        FirstAidGuide(
            title = "Poisoning",
            icon = "Science",
            category = "Environmental",
            symptoms = listOf("Nausea or vomiting", "Drowsiness or confusion", "Burns around mouth", "Chemical smell on breath"),
            steps = listOf(
                "Assess the scene and ensure your safety from fumes or chemical spills.",
                "If the poison was swallowed and the person is conscious, have them spit out any remaining material.",
                "Contact Poison Control or emergency services immediately.",
                "Identify the poison, its strength, and amount if possible (save the container).",
                "If poison is on skin or eyes, flush immediately with lukewarm water for 15-20 minutes.",
                "If the person becomes unresponsive, check breathing and start CPR."
            ),
            warnings = listOf(
                "Do not induce vomiting unless explicitly directed by Poison Control.",
                "Do not give the person anything to eat or drink (like milk or charcoal) unless told to do so."
            )
        ),
        FirstAidGuide(
            title = "Drowning",
            icon = "Waves",
            category = "Critical Care",
            symptoms = listOf("Unresponsiveness", "Blue skin or lips", "Cold skin", "Water in airway"),
            steps = listOf(
                "Get the person out of the water safely without putting yourself in danger.",
                "Lay the person on their back on a flat, firm surface.",
                "Check for breathing: tilt their head back, lift their chin, and listen/feel for breaths.",
                "If not breathing, immediately call emergency services.",
                "Give 5 initial rescue breaths. This is crucial for drowning victims.",
                "Perform CPR: alternate 30 chest compressions and 2 rescue breaths.",
                "If breathing resumes, place them in the recovery position (on their side) and cover with dry blankets to prevent hypothermia."
            ),
            warnings = listOf(
                "Do not perform abdominal thrusts to drain water from lungs, as this can cause vomiting and airway blockages.",
                "All drowning victims must receive professional medical care, even if they seem fully recovered."
            )
        )
    )
}
