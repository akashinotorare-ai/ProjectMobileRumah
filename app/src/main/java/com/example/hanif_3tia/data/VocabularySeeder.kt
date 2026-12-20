package com.example.hanif_3tia.data

import com.example.hanif_3tia.data.dao.VocabularyDao
import com.example.hanif_3tia.data.entity.VocabularyEntity

object VocabularySeeder {

    fun seedIfEmpty(dao: VocabularyDao) {
        if (dao.countAll() > 0) return

        val initialWords = listOf(

            VocabularyEntity(
                word = "Appreciate",
                phonetic = "/əˈpriː.ʃi.eɪt/",
                meaning = "Menghargai / Berterima kasih",
                example = "I really appreciate your help today. - Saya sangat menghargai bantuanmu hari ini.",
                partOfSpeech = "Verb",
                category = "Umum"
            ),
            VocabularyEntity(
                word = "Confident",
                phonetic = "/ˈkɒn.fɪ.dənt/",
                meaning = "Percaya diri",
                example = "She feels confident speaking English in class. - Dia merasa percaya diri berbicara Bahasa Inggris di kelas.",
                partOfSpeech = "Adjective",
                category = "Umum"
            ),
            VocabularyEntity(
                word = "Opportunity",
                phonetic = "/ˌɒp.əˈtjuː.nə.ti/",
                meaning = "Kesempatan / Peluang",
                example = "This internship is a great opportunity for us. - Magang ini adalah kesempatan besar bagi kita.",
                partOfSpeech = "Noun",
                category = "Umum"
            ),
            VocabularyEntity(
                word = "Schedule",
                phonetic = "/ˈskedʒ.uːl/",
                meaning = "Jadwal",
                example = "Let's check our study schedule for this week. - Mari cek jadwal belajar kita minggu ini.",
                partOfSpeech = "Noun",
                category = "Umum"
            ),
            VocabularyEntity(
                word = "Improve",
                phonetic = "/ɪmˈpruːv/",
                meaning = "Meningkatkan / Memperbaiki",
                example = "Daily practice will improve your vocabulary. - Latihan harian akan meningkatkan kosakatamu.",
                partOfSpeech = "Verb",
                category = "Umum"
            ),
            VocabularyEntity(
                word = "Fluently",
                phonetic = "/ˈfluː.ənt.li/",
                meaning = "Dengan lancar / Fasih",
                example = "He wants to speak English fluently. - Dia ingin berbicara Bahasa Inggris dengan lancar.",
                partOfSpeech = "Adverb",
                category = "Umum"
            ),
            VocabularyEntity(
                word = "Essential",
                phonetic = "/ɪˈsen.ʃəl/",
                meaning = "Sangat penting / Esensial",
                example = "Good communication is an essential skill. - Komunikasi yang baik adalah keahlian yang sangat penting.",
                partOfSpeech = "Adjective",
                category = "Umum"
            ),
            VocabularyEntity(
                word = "Collaborate",
                phonetic = "/kəˈlæb.ə.reɪt/",
                meaning = "Bekerja sama / Berkolaborasi",
                example = "Our team will collaborate on the mobile project. - Tim kami akan berkolaborasi pada proyek mobile.",
                partOfSpeech = "Verb",
                category = "Umum"
            ),
            VocabularyEntity(
                word = "Achieve",
                phonetic = "/əˈtʃiːv/",
                meaning = "Mencapai / Meraih",
                example = "Keep practicing to achieve your goal! - Terus berlatih untuk mencapai targetmu!",
                partOfSpeech = "Verb",
                category = "Umum"
            ),
            VocabularyEntity(
                word = "Curious",
                phonetic = "/ˈkjʊə.ri.əs/",
                meaning = "Ingin tahu / Penasaran",
                example = "Stay curious and never stop learning. - Tetaplah ingin tahu dan jangan pernah berhenti belajar.",
                partOfSpeech = "Adjective",
                category = "Umum"
            ),
            VocabularyEntity(
                word = "Determine",
                phonetic = "/dɪˈtɜː.mɪn/",
                meaning = "Menentukan / Bertekad",
                example = "Your habits determine your future success. - Kebiasaanmu menentukan kesuksesan masa depanmu.",
                partOfSpeech = "Verb",
                category = "Umum"
            ),
            VocabularyEntity(
                word = "Inspire",
                phonetic = "/ɪnˈspaɪər/",
                meaning = "Menginspirasi",
                example = "Great teachers inspire students to grow. - Pengajar hebat menginspirasi mahasiswa untuk berkembang.",
                partOfSpeech = "Verb",
                category = "Umum"
            ),

            VocabularyEntity(
                word = "Beverage",
                phonetic = "/ˈbev.ər.ɪdʒ/",
                meaning = "Minuman",
                example = "Would you like a hot or cold beverage? - Apakah kamu ingin minuman panas atau dingin?",
                partOfSpeech = "Noun",
                category = "Food & Drinks"
            ),
            VocabularyEntity(
                word = "Appetizer",
                phonetic = "/ˈæp.ə.taɪ.zər/",
                meaning = "Makanan pembuka",
                example = "We ordered soup as an appetizer. - Kami memesan sup sebagai makanan pembuka.",
                partOfSpeech = "Noun",
                category = "Food & Drinks"
            ),
            VocabularyEntity(
                word = "Delicious",
                phonetic = "/dɪˈlɪʃ.əs/",
                meaning = "Lezat / Enak sekali",
                example = "This fried rice is really delicious! - Nasi goreng ini benar-benar lezat!",
                partOfSpeech = "Adjective",
                category = "Food & Drinks"
            ),
            VocabularyEntity(
                word = "Ingredient",
                phonetic = "/ɪnˈɡriː.di.ənt/",
                meaning = "Bahan masakan",
                example = "Fresh ingredients make the dish taste better. - Bahan segar membuat masakan lebih enak.",
                partOfSpeech = "Noun",
                category = "Food & Drinks"
            ),
            VocabularyEntity(
                word = "Dessert",
                phonetic = "/dɪˈzɜːrt/",
                meaning = "Makanan penutup",
                example = "I would like chocolate cake for dessert. - Saya ingin kue cokelat untuk makanan penutup.",
                partOfSpeech = "Noun",
                category = "Food & Drinks"
            ),

            VocabularyEntity(
                word = "Commute",
                phonetic = "/kəˈmjuːt/",
                meaning = "Bepergian pulang-pergi (kerja/kuliah)",
                example = "I commute to campus by motorcycle every day. - Saya pergi ke kampus naik motor setiap hari.",
                partOfSpeech = "Verb",
                category = "Daily Activity"
            ),
            VocabularyEntity(
                word = "Routine",
                phonetic = "/ruːˈtiːn/",
                meaning = "Rutinitas harian",
                example = "Reading for ten minutes is part of my morning routine. - Membaca 10 menit adalah bagian rutinitas pagiku.",
                partOfSpeech = "Noun",
                category = "Daily Activity"
            ),
            VocabularyEntity(
                word = "Prepare",
                phonetic = "/prɪˈpeər/",
                meaning = "Mempersiapkan",
                example = "She prepares breakfast before leaving home. - Dia menyiapkan sarapan sebelum berangkat.",
                partOfSpeech = "Verb",
                category = "Daily Activity"
            ),
            VocabularyEntity(
                word = "Exercise",
                phonetic = "/ˈek.sə.saɪz/",
                meaning = "Berolahraga / Latihan",
                example = "We exercise at the park every Sunday morning. - Kami berolahraga di taman setiap Minggu pagi.",
                partOfSpeech = "Verb",
                category = "Daily Activity"
            ),
            VocabularyEntity(
                word = "Relax",
                phonetic = "/rɪˈlæks/",
                meaning = "Bersantai / Beristirahat",
                example = "After a busy day, I like to relax with music. - Setelah hari sibuk, saya suka bersantai sambil dengar musik.",
                partOfSpeech = "Verb",
                category = "Daily Activity"
            ),

            VocabularyEntity(
                word = "Assignment",
                phonetic = "/əˈsaɪn.mənt/",
                meaning = "Tugas kuliah / sekolah",
                example = "Don't forget to submit the mobile assignment tonight! - Jangan lupa kumpulkan tugas mobile malam ini!",
                partOfSpeech = "Noun",
                category = "Campus & Study"
            ),
            VocabularyEntity(
                word = "Lecturer",
                phonetic = "/ˈlek.tʃər.ər/",
                meaning = "Dosen / Pengajar",
                example = "Our lecturer explained Room Database very clearly. - Dosen kami menjelaskan Room Database dengan sangat jelas.",
                partOfSpeech = "Noun",
                category = "Campus & Study"
            ),
            VocabularyEntity(
                word = "Research",
                phonetic = "/rɪˈsɜːrtʃ/",
                meaning = "Penelitian / Riset",
                example = "She is doing research on mobile app usability. - Dia sedang melakukan riset tentang kegunaan aplikasi mobile.",
                partOfSpeech = "Noun",
                category = "Campus & Study"
            ),
            VocabularyEntity(
                word = "Deadline",
                phonetic = "/ˈded.laɪn/",
                meaning = "Tenggat waktu",
                example = "We finished the project before the deadline. - Kami menyelesaikan proyek sebelum tenggat waktu.",
                partOfSpeech = "Noun",
                category = "Campus & Study"
            ),
            VocabularyEntity(
                word = "Presentation",
                phonetic = "/ˌprez.ənˈteɪ.ʃən/",
                meaning = "Presentasi",
                example = "His presentation in English was very impressive. - Presentasinya dalam Bahasa Inggris sangat mengesankan.",
                partOfSpeech = "Noun",
                category = "Campus & Study"
            ),

            VocabularyEntity(
                word = "Destination",
                phonetic = "/ˌdes.tɪˈneɪ.ʃən/",
                meaning = "Tujuan perjalanan",
                example = "Bali is a popular holiday destination. - Bali adalah tujuan liburan yang populer.",
                partOfSpeech = "Noun",
                category = "Travel & Places"
            ),
            VocabularyEntity(
                word = "Itinerary",
                phonetic = "/aɪˈtɪn.ər.er.i/",
                meaning = "Rencana perjalanan",
                example = "Let's check our travel itinerary for tomorrow. - Mari cek rencana perjalanan kita untuk besok.",
                partOfSpeech = "Noun",
                category = "Travel & Places"
            ),
            VocabularyEntity(
                word = "Departure",
                phonetic = "/dɪˈpɑːr.tʃər/",
                meaning = "Keberangkatan",
                example = "The departure time is at 8:00 AM sharp. - Waktu keberangkatan tepat pukul 08.00 pagi.",
                partOfSpeech = "Noun",
                category = "Travel & Places"
            ),
            VocabularyEntity(
                word = "Luggage",
                phonetic = "/ˈlʌɡ.ɪdʒ/",
                meaning = "Bagasi / Koper",
                example = "Please keep your luggage close to you. - Harap jaga bagasi Anda tetap dekat.",
                partOfSpeech = "Noun",
                category = "Travel & Places"
            ),
            VocabularyEntity(
                word = "Landmark",
                phonetic = "/ˈlænd.mɑːrk/",
                meaning = "Ikon / Tempat terkenal",
                example = "We took photos in front of the famous landmark. - Kami berfoto di depan ikon terkenal tersebut.",
                partOfSpeech = "Noun",
                category = "Travel & Places"
            ),

            VocabularyEntity(
                word = "Grateful",
                phonetic = "/ˈɡreɪt.fəl/",
                meaning = "Bersyukur / Berterima kasih",
                example = "I am grateful for all the support from my friends. - Saya bersyukur atas semua dukungan teman-teman.",
                partOfSpeech = "Adjective",
                category = "Feelings & Mood"
            ),
            VocabularyEntity(
                word = "Enthusiastic",
                phonetic = "/ɪnˌθjuː.ziˈæs.tɪk/",
                meaning = "Antusias / Bersemangat",
                example = "The students are enthusiastic about learning English. - Para mahasiswa sangat antusias belajar Bahasa Inggris.",
                partOfSpeech = "Adjective",
                category = "Feelings & Mood"
            ),
            VocabularyEntity(
                word = "Anxious",
                phonetic = "/ˈæŋk.ʃəs/",
                meaning = "Cemas / Khawatir",
                example = "He felt a bit anxious before the speaking test. - Dia merasa sedikit cemas sebelum ujian berbicara.",
                partOfSpeech = "Adjective",
                category = "Feelings & Mood"
            ),
            VocabularyEntity(
                word = "Relieved",
                phonetic = "/rɪˈliːvd/",
                meaning = "Lega",
                example = "I was relieved when the app compiled without errors. - Saya lega saat aplikasinya terkompilasi tanpa error.",
                partOfSpeech = "Adjective",
                category = "Feelings & Mood"
            ),
            VocabularyEntity(
                word = "Proud",
                phonetic = "/praʊd/",
                meaning = "Bangga",
                example = "Be proud of every small progress you make! - Banggalah pada setiap kemajuan kecil yang kamu buat!",
                partOfSpeech = "Adjective",
                category = "Feelings & Mood"
            ),

            VocabularyEntity(
                word = "Application",
                phonetic = "/ˌæp.lɪˈkeɪ.ʃən/",
                meaning = "Aplikasi / Lamaran",
                example = "We are building an Android language application. - Kami sedang membangun aplikasi bahasa Android.",
                partOfSpeech = "Noun",
                category = "Technology & Work"
            ),
            VocabularyEntity(
                word = "Database",
                phonetic = "/ˈdeɪ.tə.beɪs/",
                meaning = "Basis data",
                example = "Room stores user data safely in a local database. - Room menyimpan data pengguna dengan aman di database lokal.",
                partOfSpeech = "Noun",
                category = "Technology & Work"
            ),
            VocabularyEntity(
                word = "Developer",
                phonetic = "/dɪˈvel.ə.pər/",
                meaning = "Pengembang perangkat lunak",
                example = "A good developer writes clean and readable code. - Pengembang yang baik menulis kode yang bersih dan mudah dibaca.",
                partOfSpeech = "Noun",
                category = "Technology & Work"
            ),
            VocabularyEntity(
                word = "Interface",
                phonetic = "/ˈɪn.tər.feɪs/",
                meaning = "Antarmuka pengguna",
                example = "This app has a simple and friendly user interface. - Aplikasi ini punya antarmuka pengguna yang sederhana dan ramah.",
                partOfSpeech = "Noun",
                category = "Technology & Work"
            ),
            VocabularyEntity(
                word = "Efficient",
                phonetic = "/ɪˈfɪʃ.ənt/",
                meaning = "Efisien / Tepat guna",
                example = "Using shortcuts makes our work much more efficient. - Memakai pintasan membuat kerja kita jauh lebih efisien.",
                partOfSpeech = "Adjective",
                category = "Technology & Work"
            )
        )

        dao.insertAll(initialWords)
    }
}
