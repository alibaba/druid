package com.alibaba.druid.sql.dialect.clickhouse.parser;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.parser.DialectFeature;
import com.alibaba.druid.sql.parser.Keywords;
import com.alibaba.druid.sql.parser.Lexer;
import com.alibaba.druid.sql.parser.SQLParserFeature;
import com.alibaba.druid.sql.parser.Token;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static com.alibaba.druid.sql.parser.DialectFeature.ParserFeature.*;

public class CKLexer extends Lexer {
    static final Keywords CK_KEYWORDS;
    int conditionalDepth;
    static final DialectFeature CK_FEATURE = new DialectFeature(
            Arrays.asList(
                    AsofJoin,
                    GlobalJoin,
                    JoinRightTableAlias,
                    ParseLimitBy,
                    TableAliasAsof
            ),
            null
    );
    static {
        Map<String, Token> map = new HashMap<>();

        map.putAll(Keywords.DEFAULT_KEYWORDS.getKeywords());

        map.put("IF", Token.IF);
        map.put("OF", Token.OF);
        map.put("CONCAT", Token.CONCAT);
        map.put("CONTINUE", Token.CONTINUE);
        map.put("MERGE", Token.MERGE);
        map.put("USING", Token.USING);

        map.put("ROW", Token.ROW);
        map.put("LIMIT", Token.LIMIT);
        map.put("SHOW", Token.SHOW);
        map.put("ALL", Token.ALL);
        map.put("GLOBAL", Token.GLOBAL);
        map.put("PARTITION", Token.PARTITION);
        map.put("ILIKE", Token.ILIKE);
        map.put("PREWHERE", Token.PREWHERE);
        map.put("QUALIFY", Token.QUALIFY);
        map.put("FORMAT", Token.FORMAT);
        map.put("SETTINGS", Token.SETTINGS);
        map.put("FINAL", Token.FINAL);
        map.put("TTL", Token.TTL);
        map.put("CODEC", Token.CODEC);
        map.remove("ANY");

        CK_KEYWORDS = new Keywords(map);
    }

    @Override
    protected Keywords loadKeywords() {
        return CK_KEYWORDS;
    }

    public CKLexer(String input, SQLParserFeature... features) {
        super(input, DbType.clickhouse);
        this.skipComment = true;
        this.keepComments = true;
        for (SQLParserFeature feature : features) {
            config(feature, true);
        }
    }

    @Override
    protected boolean dialectFeatureEnabled(DialectFeature.LexerFeature feature) {
        if (feature == DialectFeature.LexerFeature.NextTokenColon && conditionalDepth > 0) {
            return true;
        }
        return super.dialectFeatureEnabled(feature);
    }

    @Override
    protected void initDialectFeature() {
        this.dialectFeature = CK_FEATURE;
    }
}
