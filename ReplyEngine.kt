package com.example.snapwingman

object ReplyEngine {
    fun openers(raw: String): List<String> {
        val s = raw.lowercase()
        return when {
            listOf("music", "song", "spotify", "singer").any { s.contains(it) } ->
                listOf("Profile pe music ka interest dekha—abhi repeat pe kaunsa song chal raha hai?", "Music taste check karna padega 😄 tumhari all-time favourite track?", "Ek achha song recommend karogi?")
            listOf("travel", "trip", "mountain", "beach").any { s.contains(it) } ->
                listOf("Travel pasand hai? Ab tak ki favourite place kaunsi rahi?", "Agar kal free trip mile toh kahan jaana choose karogi?", "Profile mein travel vibe dikhi—mountains ya beaches?")
            listOf("book", "reading", "novel").any { s.contains(it) } ->
                listOf("Books pasand hain? Koi aisi book jo tum recommend karogi?", "Abhi kya read kar rahi ho?", "Fiction ya non-fiction—kiski taraf zyada inclination hai?")
            else ->
                listOf("Hey! Tumhari profile interesting lagi, socha hello bol doon. How's your day?", "Hi! Random question—recently kis cheez ne tumhe genuinely happy kiya?", "Hey, agar tum comfortable ho toh thodi baat karna achha lagega 🙂")
        }
    }

    // Offline starter rules. This is not a trained AI model; it is a safe MVP
    // until an optional AI backend is added with the user's explicit consent.
    fun suggest(raw: String): List<String> {
        val s = raw.lowercase()
        val candidates = when {
            listOf("hi", "hey", "hello", "hii", "heyy").any { s.contains(it) } ->
                listOf("Heyy! Aaj ka din kaisa jaa raha hai?", "Hey! Tumhari vibe kaafi chill lag rahi hai 😄", "Hi! Waise aajkal kis cheez mein busy ho?")
            listOf("busy", "work", "study", "college", "exam").any { s.contains(it) } ->
                listOf("Achha, kaafi busy schedule hai 😄 thoda break bhi leti ho?", "Kis subject ya kaam ne itna busy kar rakha hai?", "Hope sab smoothly chal raha ho. Aaj ka highlight kya tha?")
            listOf("haha", "😂", "lol", "🤣").any { s.contains(it) } ->
                listOf("Achha, hasi aa gayi matlab joke pass ho gaya 😂", "Tumhari hasi kaafi contagious lagti hai 😄", "Chalo, sense of humour match hone ke chances hain.")
            listOf("hmm", "ok", "k", "acha").any { s.contains(it) } ->
                listOf("Lagta hai main thoda boring ho gaya 😅 waise tum kis topic pe baat karna pasand karti ho?", "Chalo topic change karte hain—music, movies ya travel?", "Ek random sawaal: perfect weekend tumhare liye kaisa hota hai?")
            listOf("no", "don't", "mat", "interested", "friend").any { s.contains(it) } ->
                listOf("No worries, honestly batane ke liye thanks. Take care!", "Samajh gaya, koi pressure nahi. Have a good day!")
            else ->
                listOf("Achha, phir uske baare mein aur batao 😄", "Interesting! Tumhe ismein sabse zyada kya pasand hai?", "Waise tumhara is topic par experience kaisa raha?")
        }
        return candidates.take(3)
    }
}
