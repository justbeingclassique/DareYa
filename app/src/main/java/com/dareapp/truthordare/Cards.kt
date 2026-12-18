package com.dareapp.truthordare

import kotlin.random.Random

object Cards {
    val categories = listOf("Real Life", "Nasty", "Naughty", "Suggestive", "Explicit")

    val truths: Map<String, List<String>> = mapOf(
        "Real Life" to listOf(
            "What's the biggest lie you've told a friend that they still believe?",
            "Who here would you trust with your unlocked phone for an hour?",
            "What's the pettiest reason you've ever stopped talking to someone?",
            "What's your most embarrassing moment in public?",
            "What's a secret you've kept from your best friend?",
            "What's the most money you've wasted on something pointless?",
            "When did you last cry, and what caused it?",
            "What's one thing from your past you'd change if you could?"
        ),
        "Nasty" to listOf(
            "What's the grossest thing you've ever eaten off the floor?",
            "What's the worst smell you've ever caused, and where were you?",
            "What's the most disgusting habit you have when you're alone?",
            "What's the longest you've gone without showering?",
            "What's your most embarrassing bathroom incident?",
            "What's the nastiest thing you've ever done on a dare?",
            "What's a food combination you love that would disgust everyone here?",
            "Have you ever re-worn something you knew was dirty to impress someone?"
        ),
        "Naughty" to listOf(
            "Who here would you flirt with for a night, hypothetically?",
            "What's the most scandalous text you've ever sent to the wrong person?",
            "What's the cheekiest thing you've done in a public place?",
            "What's the most daring outfit you've ever worn?",
            "Who was your first crush, and did they ever find out?",
            "Have you ever kissed someone you shouldn't have?",
            "What's the worst date you've been on, and what went wrong?",
            "What's the most reckless thing you've done for attention?"
        ),
        "Suggestive" to listOf(
            "What's the sexiest thing anyone has ever said to you?",
            "What's your biggest turn-on that isn't physical?",
            "What's the steamiest moment you've had on a date?",
            "Describe your idea of a perfect night in with someone.",
            "What's something you've always wanted to try with a partner but never asked for?",
            "Describe your ideal kiss in three words.",
            "What do you notice first about someone you're attracted to?",
            "Which person here do you think is the best kisser, and why?"
        ),
        "Explicit" to listOf(
            "What's the hottest sex we've ever had, and what made it so good?",
            "What's your favourite way for me to go down on you?",
            "Which position makes you feel the best, and why?",
            "What's the most turned on you've ever been, and what caused it?",
            "What's a fantasy you've never told me about?",
            "What's one thing I could do differently in bed to make you come harder?",
            "What's the dirtiest thing you've thought about me this week?",
            "Where on your body do you want me to spend more time?",
            "What's the naughtiest thing you've done alone while thinking of me?",
            "Would you rather be tied up or tie me up, and what happens next?",
            "What's the most daring place you'd want us to have sex, and how would we get away with it?",
            "What's something you'd love me to say to you in bed?"
        )
    )

    val dares: Map<String, List<String>> = mapOf(
        "Real Life" to listOf(
            "Let the group read your last five sent texts out loud.",
            "Show the group your screen time for the week.",
            "Speak in an accent of the group's choice for the next three rounds.",
            "Sing the chorus of any song, as loudly as you can.",
            "Give the person on your left a genuine 30-second compliment.",
            "Do 15 push-ups, or answer one more truth.",
            "Let the group choose your profile picture for the next 24 hours.",
            "Do an impression of someone in the room until someone guesses who."
        ),
        "Nasty" to listOf(
            "Sniff the person on your right's shoe and rate it out of 10.",
            "Sniff your own armpit and describe the smell to the group.",
            "Let someone drop an ice cube down your back.",
            "Keep a mouthful of water while the group tries to make you laugh.",
            "Let the group draw on your face with a washable marker.",
            "Eat a spoonful of something the group picks from the kitchen (check allergies first).",
            "Hold an ice cube in your hand until it melts completely.",
            "Lick the lid of something the group chooses (it must be clean)."
        ),
        "Naughty" to listOf(
            "Whisper something flirty to the person on your left.",
            "Do your sexiest walk across the room.",
            "Give someone a kiss on the cheek, if they agree.",
            "Slow-dance for 30 seconds with someone who agrees.",
            "Take a selfie with your best bedroom eyes and show the group.",
            "Give a 30-second shoulder massage to someone who agrees.",
            "Do a dramatic seductive reading of the nearest product label.",
            "Let the group scroll your camera roll for 20 seconds (you pick the album)."
        ),
        "Suggestive" to listOf(
            "Say 'Good evening' in the voice you'd use to seduce someone.",
            "Whisper your biggest turn-on to someone who agrees.",
            "Do a 20-second sexy dance to a song the group picks.",
            "Tell someone here, with a straight face, what you'd do on a first date with them.",
            "Remove one item of clothing (a sock counts) in the most dramatic way possible.",
            "Let someone feed you a snack in the most sensual way possible.",
            "Write a steamy two-line poem about someone here and read it out.",
            "Give the group your best 'come here' look without laughing."
        ),
        "Explicit" to listOf(
            "Whisper in my ear, in detail, exactly what you want me to do to you tonight.",
            "Give me a 60-second lap dance.",
            "Take off one item of clothing and tell me where you want to be kissed.",
            "Kiss me slowly from my lips down to my neck, then stop and tell me what comes next.",
            "Describe, step by step, how you'd undress me right now.",
            "Show me exactly how you like to be touched, using my hand.",
            "Blindfold me and tease me with your fingertips for 60 seconds.",
            "Tell me your dirtiest fantasy in your sexiest voice.",
            "Do a striptease down to your underwear while I watch.",
            "Give me a two-minute massage that starts innocent and gets steadily dirtier.",
            "Pick a position you want to try tonight and show me with pillows.",
            "Tell me what you're going to do to me later, in the most graphic detail you can."
        )
    )
}

// Endless card generator: mixes templates with word pools, so the game
// can produce thousands of different cards without repeating.
object Gen {
    private fun pick(vararg o: String): String = o[Random.nextInt(o.size)]
    private fun num(vararg o: Int): Int = o[Random.nextInt(o.size)]
    private fun part(): String = pick(
        "neck", "ears", "inner thighs", "lower back", "chest", "stomach", "hips", "collarbone", "butt"
    )
    private fun place(): String = pick(
        "in the shower", "in the car", "on the couch", "in a hotel room",
        "against a wall", "in the kitchen", "on the stairs", "on the floor"
    )

    fun truth(cat: String): String = when (cat) {
        "Real Life" -> when (Random.nextInt(4)) {
            0 -> "What's the most ${pick("embarrassed", "nervous", "jealous", "proud", "scared")} you've ever been ${pick("at work", "at school", "on a date", "in front of family", "on holiday", "at a wedding")}?"
            1 -> "What's one thing you'd change about ${pick("your childhood", "your job", "your friendships", "how you handle money", "how you handle arguments", "your daily routine")}?"
            2 -> "Who's the ${pick("funniest", "most stubborn", "most generous", "most dramatic", "most overconfident")} person you know, and why?"
            else -> "What's a ${pick("guilty pleasure", "small lie", "regret", "fear", "dream")} you've never told anyone?"
        }
        "Nasty" -> when (Random.nextInt(3)) {
            0 -> "Have you ever ${pick("eaten something past its expiry date", "worn the same socks three days in a row", "used someone else's toothbrush", "eaten food that fell on the floor", "farted at the worst possible moment")}? Tell the full story."
            1 -> "What's the grossest ${pick("mess", "smell", "surprise")} you've ever found ${pick("in a fridge", "in a public toilet", "in a car", "in a kitchen", "in a hostel")}?"
            else -> "What's the most disgusting thing you've done ${pick("when nobody was watching", "on a dare", "while travelling", "when you were starving")}?"
        }
        "Naughty" -> when (Random.nextInt(4)) {
            0 -> "What's the most ${pick("reckless", "cheeky", "scandalous", "flirtatious")} thing you've done ${pick("at a party", "on holiday", "at work", "on a first date")}?"
            1 -> "Who was the last person you flirted with, and how did it go?"
            2 -> "What's the worst ${pick("text", "voice note", "message")} you've ever sent to the wrong person?"
            else -> "Have you ever ${pick("lied about where you were", "kissed someone you'd just met", "had a crush on a friend's partner", "snuck out of the house")}? Tell us everything."
        }
        "Suggestive" -> when (Random.nextInt(4)) {
            0 -> "What's your biggest turn-on about ${pick("someone's voice", "someone's hands", "the way someone dresses", "the way someone walks", "confidence")}?"
            1 -> "Describe your ideal ${pick("kiss", "date night", "slow dance", "night in")} in three words."
            2 -> "What's the steamiest ${pick("dream", "date", "text", "kiss")} you've ever had?"
            else -> "What part of ${pick("a partner's body", "someone's outfit", "someone's style")} do you notice first?"
        }
        "Explicit" -> when (Random.nextInt(7)) {
            0 -> "What's the hottest thing we've done ${place()}? Describe it in detail."
            1 -> "What's one thing you want me to do to your ${part()} that I haven't yet?"
            2 -> "What's a fantasy involving ${pick("a stranger", "a blindfold", "role play", "a public place", "being tied up", "a hotel night away")} that you've never told me about?"
            3 -> "What's your favourite way for me to ${pick("kiss you", "touch you", "tease you", "undress you", "wake you up", "take control")}?"
            4 -> "How do you like it best: ${pick("slow and gentle or rough and hungry", "lights on or lights off", "you in control or me in control", "a long tease or quick and urgent")}?"
            5 -> "On a scale of 1 to 10, how much do you want me right now, and what would you want first?"
            else -> "What's something you'd like us to try with ${pick("a blindfold", "ice", "massage oil", "a feather", "role play", "a new toy")}? How would you use it?"
        }
        else -> ""
    }

    fun dare(cat: String): String = when (cat) {
        "Real Life" -> when (Random.nextInt(4)) {
            0 -> "For the next ${num(2, 3, 5)} minutes, ${pick("speak only in questions", "talk in a whisper", "end every sentence with 'darling'", "refer to yourself in the third person")}."
            1 -> "Do ${num(10, 15, 20, 25)} ${pick("squats", "push-ups", "jumping jacks", "sit-ups")} right now."
            2 -> "Let the group ${pick("read your last three sent messages aloud", "pick your next profile picture", "choose a nickname you must use all night")}."
            else -> "Impersonate ${pick("someone in this room", "a famous singer", "a cartoon character", "your boss")} until someone guesses who it is."
        }
        "Nasty" -> when (Random.nextInt(4)) {
            0 -> "Sniff your own ${pick("sock", "shirt", "shoe", "breath (cup your hand)")} and describe it in detail."
            1 -> "Taste a tiny spoonful of ${pick("ketchup and mustard", "hot sauce", "pickle juice", "soy sauce and honey", "lemon juice")} (check allergies first)."
            2 -> "Hold ${pick("an ice cube in your fist", "an ice cube against your neck")} for ${num(20, 30, 45)} seconds without flinching."
            else -> "Let the group draw ${pick("a moustache", "a tattoo", "a silly face")} on your ${pick("face", "arm", "forehead")} with washable marker."
        }
        "Naughty" -> when (Random.nextInt(3)) {
            0 -> "Whisper a ${pick("flirty", "outrageous", "dramatic")} compliment to ${pick("the person on your left", "the person across from you", "your partner")}."
            1 -> "${pick("Slow-dance with someone who agrees", "Hold intense eye contact with someone who agrees", "Give a shoulder massage to someone who agrees", "Strike your hottest pose and hold it")} for ${num(20, 30, 45)} seconds."
            else -> "Give your best pick-up line to ${pick("the person on your right", "the person across from you", "your partner")}, then rate their reaction."
        }
        "Suggestive" -> when (Random.nextInt(4)) {
            0 -> "Say '${pick("Good evening", "Come here", "I've been waiting for you", "Do you need a hand with that")}' in your most seductive voice."
            1 -> "Do a ${num(15, 20, 30)}-second ${pick("slow sexy dance", "body roll", "shoulder shimmy")} to a song the group picks."
            2 -> "Whisper something sweet and dirty to someone who agrees."
            else -> "Write a steamy ${pick("two-line poem", "text message", "pick-up line")} about someone here and read it out."
        }
        "Explicit" -> when (Random.nextInt(8)) {
            0 -> "Kiss and tease my ${part()} for ${num(20, 30, 45, 60)} seconds."
            1 -> "Whisper in my ear, in detail, exactly what you want to do to me tonight."
            2 -> "Give me a ${num(30, 45, 60)}-second lap dance."
            3 -> "Take off one item of clothing, then guide my hand to where you want to be touched."
            4 -> "Describe, step by step, how you'd undress me ${place()}."
            5 -> "Blindfold me and tease my ${part()} with ${pick("your fingertips", "an ice cube", "a feather", "your lips", "your breath")} for ${num(30, 45, 60)} seconds."
            6 -> "Tell me, in the dirtiest voice you've got, what you're going to do to me when we're alone."
            else -> "Use only your mouth to explore my ${part()} for ${num(20, 30, 45)} seconds."
        }
        else -> ""
    }
}
