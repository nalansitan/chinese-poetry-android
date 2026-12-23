package com.nalansitan.chinesepoetry.domain.model

/** 目录仅保存有序引用。一次校勘、一次收藏，在所有专题中生效。 */
data class ReadingCollection(val name: String, val ids: List<String>)

object Library {
    val themes = linkedMapOf(
        "landscape" to ReadingCollection("山水游记", listOf(
            "guwen_07_004", // 桃花源记
            "guwen_11_006", // 石钟山记
            "guwen_11_020", // 游褒禅山记
            "guwen_09_010", // 小石城山记
            "guwen_09_007", // 愚溪诗序
            "guwen_12_014", // 沧浪亭记
        )),
        "tower" to ReadingCollection("亭台楼阁", listOf(
            "guwen_07_009", // 滕王阁序
            "guwen_09_016", // 岳阳楼记
            "guwen_10_007", // 醉翁亭记
            "guwen_09_013", // 黄冈竹楼记
            "guwen_10_006", // 丰乐亭记
            "guwen_11_002", // 喜雨亭记
            "guwen_11_004", // 超然台记
            "guwen_11_005", // 放鹤亭记
            "guwen_11_015", // 黄州快哉亭记
        )),
        "fu" to ReadingCollection("辞赋铭序", listOf(
            "guwen_11_009", // 前赤壁赋
            "guwen_11_010", // 后赤壁赋
            "guwen_07_014", // 阿房宫赋
            "guwen_10_008", // 秋声赋
            "guwen_07_003", // 归去来兮辞
            "guwen_07_013", // 陋室铭
            "guwen_07_002", // 兰亭集序
            "guwen_07_011", // 春夜宴桃李园序
        )),
        "letter" to ReadingCollection("书信表奏", listOf(
            "guwen_06_015", // 前出师表
            "guwen_06_016", // 后出师表
            "guwen_07_001", // 陈情表
            "guwen_05_015", // 报任安书
            "guwen_04_015", // 谏逐客书
            "guwen_07_007", // 谏太宗十思疏
            "guwen_06_010", // 答苏武书
            "guwen_11_014", // 上枢密韩太尉书
        )),
        "essay" to ReadingCollection("论说名篇", listOf(
            "guwen_08_001", // 师说
            "guwen_07_019", // 杂说·马说
            "guwen_09_004", // 捕蛇者说
            "guwen_06_005", // 过秦论
            "guwen_11_013", // 六国论
            "guwen_07_015", // 原道
            "guwen_09_020", // 朋党论
            "guwen_10_003", // 五代史伶官传序
            "guwen_11_018", // 读孟尝君传
            "guwen_10_018", // 贾谊论
        )),
        "people" to ReadingCollection("人物与史事", listOf(
            "guwen_01_008", // 曹刿论战
            "guwen_01_017", // 烛之武退秦师
            "guwen_04_004", // 邹忌讽齐王纳谏
            "guwen_04_009", // 触龙说赵太后
            "guwen_04_013", // 唐雎不辱使命
            "guwen_05_009", // 屈原列传
            "guwen_07_005", // 五柳先生传
            "guwen_09_005", // 种树郭橐驼传
            "guwen_08_017", // 祭十二郎文
        )),
    )
    val selections = themes + ("selected" to ReadingCollection(
        "古文名篇", themes.values.flatMap { it.ids }.distinct()
    ))
    val books = linkedMapOf("lun_yu" to "论语", "mengzi" to "孟子", "daxue" to "大学", "zhongyong" to "中庸")
    val aliases = mapOf(
        "赤壁赋" to listOf("前赤壁赋", "后赤壁赋"),
        "出师表" to listOf("前出师表", "后出师表"),
        "滕王阁" to listOf("滕王阁序"),
        "兰亭序" to listOf("兰亭集序"),
        "马说" to listOf("杂说·马说"),
        "归去来辞" to listOf("归去来兮辞"),
        "伶官传序" to listOf("五代史伶官传序")
    )
    val analects = listOf(
        "学而篇",
        "为政篇",
        "八佾篇",
        "里仁篇",
        "公冶长篇",
        "雍也篇",
        "述而篇",
        "泰伯篇",
        "子罕篇",
        "乡党篇",
        "先进篇",
        "颜渊篇",
        "子路篇",
        "宪问篇",
        "卫灵公篇",
        "季氏篇",
        "阳货篇",
        "微子篇",
        "子张篇",
        "尧曰篇",
    )
    val mencius = listOf(
        "孟子·梁惠王上",
        "孟子·梁惠王下",
        "孟子·公孙丑上",
        "孟子·公孙丑下",
        "孟子·滕文公上",
        "孟子·滕文公下",
        "孟子·离娄上",
        "孟子·离娄下",
        "孟子·万章上",
        "孟子·万章下",
        "孟子·告子上",
        "孟子·告子下",
        "孟子·尽心上",
        "孟子·尽心下",
    )
    // 同名篇目以组名区分，顺序沿用官方底库。
    val chuCi = linkedMapOf(
        "离骚" to "离骚",
        "九歌" to "东皇太一 云中君 湘君 湘夫人 大司命 少司命 东君 河伯 山鬼 国殇 礼魂",
        "天问" to "天问",
        "九章" to "惜诵 涉江 哀郢 抽思 怀沙 思美人 惜往日 橘颂 悲回风",
        "远游" to "远游",
        "卜居" to "卜居",
        "渔父" to "渔父",
        "九辩" to "九辩",
        "招魂" to "招魂",
        "大招" to "大招",
        "惜誓" to "惜誓",
        "招隐士" to "招隐士",
        "七谏" to "初放 沉江 怨世 怨思 自悲 哀命 谬谏",
        "哀时命" to "哀时命",
        "九怀" to "匡机 通路 危俊 昭世 尊嘉 蓄英 思忠 陶壅 株昭",
        "九叹" to "逢纷 离世 怨思 远逝 惜贤 忧苦 愍命 思古 远游",
        "九思" to "逢尤 怨上 疾世 悯上 遭厄 悼乱 伤时 哀岁 守志",
    ).flatMap { (section, titles) -> titles.split(" ").map { "$section·$it" } }
}
