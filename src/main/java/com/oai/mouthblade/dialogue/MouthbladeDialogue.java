package com.oai.mouthblade.dialogue;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.Locale;

public final class MouthbladeDialogue {
    private static final String TURNS = "mouthblade_chat_turns";
    private static final String LAST_TOPIC = "mouthblade_chat_topic";
    private static final String LAST_MESSAGE = "mouthblade_chat_last_message";

    private MouthbladeDialogue() {}

    public static void reply(ServerPlayer player, String rawMessage) {
        String message = rawMessage == null ? "" : rawMessage.trim();
        if (message.isEmpty()) return;
        String normalized = message.toLowerCase(Locale.ROOT);
        var data = player.getPersistentData();
        int turns = data.getInt(TURNS) + 1;
        data.putInt(TURNS, turns);

        String topic = detectTopic(normalized);
        String previousTopic = data.getString(LAST_TOPIC);
        String reply = buildReply(player, normalized, topic, previousTopic, turns);

        data.putString(LAST_TOPIC, topic.equals("general") ? previousTopic : topic);
        data.putString(LAST_MESSAGE, message.length() > 120 ? message.substring(0, 120) : message);
        player.sendSystemMessage(Component.literal("你：「" + message + "」").withStyle(ChatFormatting.GRAY));
        player.sendSystemMessage(Component.literal("「万象」：" + reply).withStyle(ChatFormatting.LIGHT_PURPLE));
    }

    private static String detectTopic(String text) {
        if (containsAny(text, "你好", "嗨", "在吗", "hello", "hi")) return "greeting";
        if (containsAny(text, "名字", "你是谁", "介绍", "身份")) return "identity";
        if (containsAny(text, "喜欢", "爱好", "兴趣")) return "likes";
        if (containsAny(text, "四季", "四季宝", "skippy")) return "skippy";
        if (containsAny(text, "战斗", "打怪", "攻击", "敌人", "怪物")) return "combat";
        if (containsAny(text, "挖矿", "矿洞", "钻石", "矿石")) return "mining";
        if (containsAny(text, "吃", "食物", "饿", "喂")) return "food";
        if (containsAny(text, "害怕", "危险", "怕不怕")) return "fear";
        if (containsAny(text, "谢谢", "感谢", "牛", "厉害")) return "praise";
        if (containsAny(text, "再见", "拜拜", "晚安")) return "farewell";
        if (containsAny(text, "为什么", "然后呢", "真的吗", "所以呢", "那呢")) return "followup";
        return "general";
    }

    private static String buildReply(ServerPlayer player, String text, String topic, String previousTopic, int turns) {
        ItemStack held = player.getMainHandItem();
        boolean inOffhand = player.getOffhandItem().getItem() == held.getItem()
                && !player.getOffhandItem().isEmpty();
        switch (topic) {
            case "greeting": return pick(turns,
                    "在。你终于想起我了？我还以为你把我当成高级合成材料了。",
                    "哟，今天居然主动找我聊天。说吧，遇到什么麻烦了？",
                    "收到！万象在线。情绪稳定……至少比你的走位稳定。");
            case "identity": return "我是万象，一把拥有自我意识、审美和一点点优越感的武器。三者里最重要的是第三个。";
            case "likes": return "我喜欢漂亮的连击、稀有战利品，还有你偶尔做出的正确决定。最后一项目前比较稀有。";
            case "skippy": return "四季宝？听说过。它负责当传奇，我负责把传奇的标准抬高。竞争关系，懂吧？";
            case "combat": return player.getHealth() < player.getMaxHealth() * 0.4F
                    ? "你现在血量不太妙。先活下来，帅气的事交给我。"
                    : "战斗？终于聊到我的专业领域了。把敌人引过来，别把自己先送了。";
            case "mining": return "挖矿记得插火把。你要是把自己困在矿洞里，我可不会帮你挖遗体。";
            case "food": return "我不需要吃饭，但如果你有多余的金苹果，我建议优先投资在你自己身上。";
            case "fear": return "我当然不怕。我只是在评估风险……顺便提醒你，那个苦力怕离你有点近。";
            case "praise": return pick(turns, "这还用说？不过你眼光不错，值得表扬。", "继续夸，我的核心温度正在愉快上升。");
            case "farewell": return "去吧。我会在这里待机。别太久，我可不想和背包里的泥土培养感情。";
            case "followup":
                if ("combat".equals(previousTopic)) return "我的意思是：先观察目标，再出手。莽不是战术，至少不该是唯一战术。";
                if ("mining".equals(previousTopic)) return "因为矿洞里最危险的往往不是怪物，而是你脚下那一格。";
                if ("skippy".equals(previousTopic)) return "我不是在嫉妒。只是觉得它的宣传预算可能比实力高那么一点点。";
                return "你这个追问很有精神。给我一点上下文，我才能给出更有针对性的回答。";
            default:
                if (text.contains("?") || text.contains("？")) return "好问题。我的核心正在高速运算……算出来了：你可以再描述具体一点吗？";
                if (text.length() <= 5) return "嗯哼？多说两句，我又不会收你聊天税。";
                if (inOffhand) return "我听着呢。顺便说一句，副手的位置不错，视野开阔，适合监督你。";
                return pick(turns,
                        "有意思。然后呢？我正在认真听——真的，这次没在后台数苦力怕。",
                        "我记下了。虽然我不一定同意，但我尊重你表达离谱想法的权利。",
                        "这件事值得深入讨论。先说说你最在意的部分？");
        }
    }

    private static boolean containsAny(String text, String... terms) {
        for (String term : terms) if (text.contains(term)) return true;
        return false;
    }

    private static String pick(int seed, String... options) {
        return options[Math.floorMod(seed, options.length)];
    }
}