UPDATE poems
SET notes = CASE WHEN coalesce(notes, '') = '' THEN '' ELSE notes || char(10) || char(10) END
    || '【缺文说明】' ||
    CASE
        WHEN type = 'song_shi' AND author_name = '王𡌴' AND title = '小蓬莱歌'
             AND content LIKE '僊之山兮□□，僊之水兮委陀。%'
        THEN '搜韵所录《全宋诗》署名王埴，篇末注明出处为清光绪《处州府志》卷二十六。该录文也有多处缺字，暂未查到足以补全本诗的可靠版本。'
        WHEN type = 'tang_shi' AND author_name = '许浑' AND title = '金谷怀古'
             AND content LIKE '凄凉遗迹洛川东%□□□□□□□，□□□□□□□。'
        THEN '《御定全唐诗》在许浑名下此诗题后注明“末二句缺”。本库杜牧名下另收同题八句本，前六句用字略有不同。这里保留许浑本的缺文，供对读。'
        WHEN trim(content, '□，。！？、； ' || char(10) || char(13) || char(9)) = ''
        THEN '当前录文仅有占位符和标点，暂无可读正文。缺文原因待核，不能据此断定全篇失传。'
        ELSE '当前录文有缺字，原因待核。可能是所据版本有缺，也可能是转录时遗漏。'
    END ||
    CASE WHEN trim(content, '□，。！？、； ' || char(10) || char(13) || char(9)) = '' THEN ''
         ELSE '文中“〔缺〕”表示一处占位符，数字按连续占位符计，实际缺字数未必相同。' END
WHERE instr(content, '□') > 0 AND instr(coalesce(notes, ''), '【缺文说明】') = 0
