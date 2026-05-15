package com.example.nalla_nudii.data

object SeedData {
    fun terms(): List<TermEntity> = listOf(
        TermEntity(english = "Gravity", kannada = "ಗುರುತ್ವಾಕರ್ಷಣೆ", explanation = "ವಸ್ತುಗಳನ್ನು ಭೂಮಿಯ ಕಡೆಗೆ ಸೆಳೆಯುವ ಬಲ.", example = "ಆಪಲ್ ನೆಲಕ್ಕೆ ಬೀಳುವುದು ಗುರುತ್ವಾಕರ್ಷಣೆಯಿಂದ.", subject = Subject.SCIENCE.value, phonetic = "/ˈɡrævɪti/"),
        TermEntity(english = "Photosynthesis", kannada = "ಪ್ರಕಾಶ ಸಂಶ್ಲೇಷಣೆ", explanation = "ಸಸ್ಯಗಳು ಸೂರ್ಯರಶ್ಮಿಯಿಂದ ಆಹಾರ ತಯಾರಿಸುವ ಪ್ರಕ್ರಿಯೆ.", example = "ಎಲೆಗಳು ಪ್ರಕಾಶ ಸಂಶ್ಲೇಷಣೆ ಮಾಡಿ ಗ್ಲೂಕೋಸ್ ತಯಾರಿಸುತ್ತವೆ.", subject = Subject.SCIENCE.value, phonetic = "/ˌfoʊtoʊˈsɪnθəsɪs/"),
        TermEntity(english = "Force", kannada = "ಬಲ", explanation = "ವಸ್ತುವಿನ ಚಲನೆಯನ್ನು ಬದಲಿಸುವ ತಳ್ಳುವಿಕೆ ಅಥವಾ ಎಳೆಯುವಿಕೆ.", example = "ಬಾಗಿಲನ್ನು ತೆಗೆಯಲು ಬಲ ಬಳಸುತ್ತೇವೆ.", subject = Subject.SCIENCE.value, phonetic = "/fɔːrs/"),
        TermEntity(english = "Atom", kannada = "ಅಣು", explanation = "ದ್ರವ್ಯದ ಅತಿ ಚಿಕ್ಕ ಕಣ.", example = "ನೀರು ಹೈಡ್ರೋಜನ್ ಮತ್ತು ಆಮ್ಲಜನಕ ಅಣುಗಳಿಂದ બનેದುದು.", subject = Subject.SCIENCE.value, phonetic = "/ˈætəm/"),
        TermEntity(english = "Ecosystem", kannada = "ಪರಿಸರ ವ್ಯವಸ್ಥೆ", explanation = "ಜೀವಿಗಳು ಮತ್ತು ಅವುಗಳ ಸುತ್ತಲಿನ ಪರಿಸರದ ಪರಸ್ಪರ ಸಂಬಂಧ.", example = "ಕಾಡು ಒಂದು ಪರಿಸರ ವ್ಯವಸ್ಥೆ.", subject = Subject.SCIENCE.value, phonetic = "/ˈiːkoʊsɪstəm/"),
        TermEntity(english = "Equation", kannada = "ಸಮೀಕರಣ", explanation = "ಎರಡು ಪ್ರಮಾಣಗಳು ಸಮಾನವೆಂದು ತೋರಿಸುವ ಗಣಿತ ವಾಕ್ಯ.", example = "x + 2 = 5 ಒಂದು ಸಮೀಕರಣ.", subject = Subject.MATH.value, phonetic = "/ɪˈkweɪʒən/"),
        TermEntity(english = "Algebra", kannada = "ಬೀಜಗಣಿತ", explanation = "ಅಕ್ಷರಗಳು ಮತ್ತು ಸಂಖ್ಯೆಗಳ ಮೂಲಕ ಗಣಿತ ಸಮಸ್ಯೆಗಳನ್ನು ಪರಿಹರಿಸುವ ವಿಧಾನ.", example = "ಬೀಜಗಣಿತದಲ್ಲಿ x, y ಬಳಸಿ ಲೆಕ್ಕ ಹಾಕುತ್ತಾರೆ.", subject = Subject.MATH.value, phonetic = "/ˈældʒɪbrə/"),
        TermEntity(english = "Percentage", kannada = "ಶೇಕಡಾವಾರು", explanation = "100 ರಲ್ಲಿ ಒಂದು ಭಾಗದ ಮಾನ.", example = "50% ಎಂದರೆ ಅರ್ಧ ಭಾಗ.", subject = Subject.MATH.value, phonetic = "/pərˈsentɪdʒ/"),
        TermEntity(english = "Geometry", kannada = "ರೇಖಾಗಣಿತ", explanation = "ಆಕಾರ, ಗಾತ್ರ ಮತ್ತು ಸ್ಥಳದ ಅಧ್ಯಯನ.", example = "ತ್ರಿಭುಜದ ಕೋನಗಳ ಮೊತ್ತ 180 ಡಿಗ್ರಿ.", subject = Subject.MATH.value, phonetic = "/dʒiˈɑːmətri/"),
        TermEntity(english = "Profit", kannada = "ಲಾಭ", explanation = "ಮಾರಾಟದ ಮೊತ್ತವು ವೆಚ್ಚಕ್ಕಿಂತ ಹೆಚ್ಚು ಇದ್ದರೆ ಉಳಿಯುವ ಮೊತ್ತ.", example = "100 ರೂ.ಗೆ ಕೊಂಡದ್ದು 120 ರೂ.ಗೆ ಮಾರಿದರೆ 20 ರೂ. ಲಾಭ.", subject = Subject.COMMERCE.value, phonetic = "/ˈprɑːfɪt/"),
        TermEntity(english = "Loss", kannada = "ನಷ್ಟ", explanation = "ವೆಚ್ಚಕ್ಕಿಂತ ಮಾರಾಟದ ಮೊತ್ತ ಕಡಿಮೆ ಇದ್ದಾಗ ಉಂಟಾಗುವ ಕಡಿತ.", example = "500 ರೂ.ಗೆ ಕೊಂಡ ವಸ್ತು 450 ರೂ.ಗೆ ಮಾರಿದರೆ 50 ರೂ. ನಷ್ಟ.", subject = Subject.COMMERCE.value, phonetic = "/lɔːs/"),
        TermEntity(english = "Budget", kannada = "ಬಜೆಟ್", explanation = "ಆದಾಯ ಮತ್ತು ವೆಚ್ಚದ ಪೂರ್ವ ಯೋಜನೆ.", example = "ತಿಂಗಳ ಖರ್ಚಿಗೆ ಕುಟುಂಬ ಬಜೆಟ್ ಮಾಡಬಹುದು.", subject = Subject.COMMERCE.value, phonetic = "/ˈbʌdʒɪt/"),
        TermEntity(english = "Invoice", kannada = "ಸರಕುಪಟ್ಟಿ", explanation = "ಮಾರಾಟವಾದ ವಸ್ತು ಅಥವಾ ಸೇವೆಯ ವಿವರಗಳಿರುವ ಬಿಲ್.", example = "ದುಕಾನವು ಖರೀದಿಗೆ ಸರಕುಪಟ್ಟಿ ನೀಡುತ್ತದೆ.", subject = Subject.COMMERCE.value, phonetic = "/ˈɪnvɔɪs/"),
        TermEntity(english = "Democracy", kannada = "ಪ್ರಜಾಪ್ರಭುತ್ವ", explanation = "ಜನರು ತಮ್ಮ ಪ್ರತಿನಿಧಿಗಳನ್ನು ಆಯ್ಕೆ ಮಾಡುವ ಆಡಳಿತ ಪದ್ಧತಿ.", example = "ಭಾರತ ಪ್ರಜಾಪ್ರಭುತ್ವ ರಾಷ್ಟ್ರ.", subject = Subject.SOCIAL.value, phonetic = "/dɪˈmɑːkrəsi/"),
        TermEntity(english = "Constitution", kannada = "ಸಂವಿಧಾನ", explanation = "ದೇಶದ ಮೂಲ ಕಾನೂನು ಮತ್ತು ನಿಯಮಗಳ ಸಂಗ್ರಹ.", example = "ಭಾರತ ಸಂವಿಧಾನವು ನಾಗರಿಕರ ಹಕ್ಕುಗಳನ್ನು ರಕ್ಷಿಸುತ್ತದೆ.", subject = Subject.SOCIAL.value, phonetic = "/ˌkɑːnstɪˈtuːʃən/"),
        TermEntity(english = "Latitude", kannada = "ಅಕ್ಷಾಂಶ", explanation = "ಭೂಮಿಯ ಮೇಲಿನ ಸ್ಥಳದ ಉತ್ತರ-ದಕ್ಷಿಣ ಸ್ಥಾನವನ್ನು ಸೂಚಿಸುವ ರೇಖೆ.", example = "ಬೆಂಗಳೂರು ಸುಮಾರು 13° ಉತ್ತರ ಅಕ್ಷಾಂಶದಲ್ಲಿ ಇದೆ.", subject = Subject.SOCIAL.value, phonetic = "/ˈlætɪtuːd/"),
        TermEntity(english = "Inflation", kannada = "ದುಬಾರಿ", explanation = "ವಸ್ತುಗಳ ಬೆಲೆಗಳು ನಿರಂತರವಾಗಿ ಏರಿಕೆಯಾಗುವ ಸ್ಥಿತಿ.", example = "ದುಬಾರಿಯಿಂದ ದಿನನಿತ್ಯದ ಖರ್ಚು ಹೆಚ್ಚಾಗುತ್ತದೆ.", subject = Subject.SOCIAL.value, phonetic = "/ɪnˈfleɪʃən/")
    )
}
