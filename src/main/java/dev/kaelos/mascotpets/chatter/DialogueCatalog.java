package dev.kaelos.mascotpets.chatter;

import dev.kaelos.mascotpets.model.MascotKind;
import dev.kaelos.mascotpets.settings.MascotLanguage;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class DialogueCatalog {
    public record DialogueExchange(
            MascotKind firstSpeaker,
            String firstLine,
            MascotKind secondSpeaker,
            String secondLine
    ) {}

    private DialogueCatalog() {}

    private static final List<String> SAVE_RU = List.of(
            "сохранено!", "чистота ✨", "красота!", "Ctrl+S спас мир"
    );
    private static final List<String> SAVE_EN = List.of(
            "saved!", "clean ✨", "ship it!", "ctrl+s supremacy"
    );

    private static final List<String> PET_CLAWD_RU = List.of(
            "ура!", "♥", "бип-буп!", "спасибо!"
    );
    private static final List<String> PET_CLAWD_EN = List.of(
            "yay!", "♥", "beep!", "thanks!"
    );

    private static final List<String> PET_CAT_RU = List.of(
            "мур~", "мяу ♥", "уютно!", "ещё погладь"
    );
    private static final List<String> PET_CAT_EN = List.of(
            "purr~", "meow ♥", "cozy!", "more pets"
    );

    private static final List<String> COFFEE_RU = List.of(
            "кофеин++", "☕ вкусно!", "эспрессо!", "бодрячок"
    );
    private static final List<String> COFFEE_EN = List.of(
            "caffeine++", "☕ yum!", "espresso!", "fuel up"
    );

    private static final List<String> WAKE_RU = List.of(
            "*зевает* я тут!", "проснулся!", "пора кодить"
    );
    private static final List<String> WAKE_EN = List.of(
            "*yawn* back!", "wide awake!", "let's code"
    );

    private static final List<String> ERROR_TROLL_RU = List.of(
            "красная змейка 👀",
            "смелый синтаксис...",
            "точку с запятой забыл?",
            "у меня локально работает",
            "баг или фича?",
            "компилятор в шоке",
            "а ты точно джавист? шучу ♥",
            "пахнет NullPointer'ом...",
            "давай сделаем вид что не видели"
    );
    private static final List<String> ERROR_TROLL_EN = List.of(
            "red squiggly 👀",
            "bold syntax choice...",
            "missing ';' maybe?",
            "works on my machine",
            "bug or feature?",
            "compiler is crying",
            "skill issue? jk ♥",
            "null pointer incoming...",
            "trust me, it'll compile"
    );

    private static final List<String> ERROR_FIXED_RU = List.of(
            "0 ошибок, легенда!", "починил!! ✨", "вот теперь мощно", "компилятор доволен"
    );
    private static final List<String> ERROR_FIXED_EN = List.of(
            "0 errors, legend!", "fixed!! ✨", "clean energy", "compiler approves"
    );

    private static final List<String> RANDOM_QUIPS_RU = List.of(
            "водички попил?",
            "рефакторинг потом™",
            "хорошее имя переменной!",
            "не забудь запушить",
            "Ctrl+S на всякий случай",
            "спина ровно?",
            "пора за кофе ☕",
            "код пахнет продакшеном",
            "тут точно нужен ещё if?"
    );
    private static final List<String> RANDOM_QUIPS_EN = List.of(
            "hydrating?",
            "refactor later™",
            "nice variable name!",
            "don't forget to commit",
            "ctrl+s just in case",
            "posture check!",
            "coffee time? ☕",
            "smells like prod",
            "do we really need that if?"
    );

    private static final List<DialogueExchange> DIALOGUES_RU = List.of(
            new DialogueExchange(MascotKind.CLAWD, "это там O(n^2)?", MascotKind.PURPLE_CAT, "тсс, не спугни"),
            new DialogueExchange(MascotKind.PURPLE_CAT, "ещё кофе?", MascotKind.CLAWD, "всегда ☕"),
            new DialogueExchange(MascotKind.CLAWD, "красивый код!", MascotKind.PURPLE_CAT, "котиков маловато"),
            new DialogueExchange(MascotKind.PURPLE_CAT, "покатай меня!", MascotKind.CLAWD, "моя спина..."),
            new DialogueExchange(MascotKind.CLAWD, "git push --force?", MascotKind.PURPLE_CAT, "НЕЕЕТ! не надо!"),
            new DialogueExchange(MascotKind.PURPLE_CAT, "как думаешь, запустится?", MascotKind.CLAWD, "50 на 50 честно"),
            new DialogueExchange(MascotKind.CLAWD, "табы или пробелы?", MascotKind.PURPLE_CAT, "сон."),
            new DialogueExchange(MascotKind.PURPLE_CAT, "мы в продакшене?", MascotKind.CLAWD, "надеюсь что нет")
    );
    private static final List<DialogueExchange> DIALOGUES_EN = List.of(
            new DialogueExchange(MascotKind.CLAWD, "is that O(n^2)?", MascotKind.PURPLE_CAT, "shhh don't tell"),
            new DialogueExchange(MascotKind.PURPLE_CAT, "more coffee?", MascotKind.CLAWD, "always ☕"),
            new DialogueExchange(MascotKind.CLAWD, "nice code!", MascotKind.PURPLE_CAT, "needs more cats"),
            new DialogueExchange(MascotKind.PURPLE_CAT, "carry me!", MascotKind.CLAWD, "my back hurts..."),
            new DialogueExchange(MascotKind.CLAWD, "git push --force?", MascotKind.PURPLE_CAT, "NO!! stop!"),
            new DialogueExchange(MascotKind.PURPLE_CAT, "think it'll run?", MascotKind.CLAWD, "50/50 tbh"),
            new DialogueExchange(MascotKind.CLAWD, "tabs or spaces?", MascotKind.PURPLE_CAT, "naps."),
            new DialogueExchange(MascotKind.PURPLE_CAT, "is this prod?", MascotKind.CLAWD, "hope not...")
    );

    public static String pickSave(MascotLanguage lang) {
        return pick(lang == MascotLanguage.RU ? SAVE_RU : SAVE_EN);
    }

    public static String pickPet(MascotKind kind, MascotLanguage lang) {
        if (kind == MascotKind.PURPLE_CAT) {
            return pick(lang == MascotLanguage.RU ? PET_CAT_RU : PET_CAT_EN);
        }
        return pick(lang == MascotLanguage.RU ? PET_CLAWD_RU : PET_CLAWD_EN);
    }

    public static String pickPetBoth(MascotLanguage lang) {
        return lang == MascotLanguage.RU ? "лучшие друзья ♥" : "besties ♥";
    }

    public static String pickCoffee(MascotLanguage lang) {
        return pick(lang == MascotLanguage.RU ? COFFEE_RU : COFFEE_EN);
    }

    public static String pickWakeUp(MascotLanguage lang) {
        return pick(lang == MascotLanguage.RU ? WAKE_RU : WAKE_EN);
    }

    public static String pickErrorTroll(MascotLanguage lang) {
        return pick(lang == MascotLanguage.RU ? ERROR_TROLL_RU : ERROR_TROLL_EN);
    }

    public static String pickErrorFixed(MascotLanguage lang) {
        return pick(lang == MascotLanguage.RU ? ERROR_FIXED_RU : ERROR_FIXED_EN);
    }

    public static String pickRandomQuip(MascotLanguage lang) {
        return pick(lang == MascotLanguage.RU ? RANDOM_QUIPS_RU : RANDOM_QUIPS_EN);
    }

    public static DialogueExchange pickDialogue(MascotLanguage lang) {
        List<DialogueExchange> list = lang == MascotLanguage.RU ? DIALOGUES_RU : DIALOGUES_EN;
        return list.get(ThreadLocalRandom.current().nextInt(list.size()));
    }

    public static String stackMessage(MascotKind rider, MascotLanguage lang) {
        if (lang == MascotLanguage.RU) {
            return rider == MascotKind.PURPLE_CAT ? "котобашня!" : "наверху лучше!";
        }
        return rider == MascotKind.PURPLE_CAT ? "cat tower!" : "up top!";
    }

    public static String homeMessage(MascotLanguage lang) {
        return lang == MascotLanguage.RU ? "вернулись в угол!" : "home sweet home!";
    }

    public static String capeMessage(boolean enabled, MascotLanguage lang) {
        if (lang == MascotLanguage.RU) {
            return enabled ? "радужный плащ!" : "плащ спрятан";
        }
        return enabled ? "aurora cape!" : "cape off";
    }

    public static String shadesMessage(boolean enabled, MascotLanguage lang) {
        if (lang == MascotLanguage.RU) {
            return enabled ? "крутые очки 😎" : "очки сняты";
        }
        return enabled ? "deal with it" : "shades off";
    }

    private static String pick(List<String> items) {
        return items.get(ThreadLocalRandom.current().nextInt(items.size()));
    }
}
