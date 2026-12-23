package com.alibaba.druid.sql.dialect.sqlserver.ast.expr;

import com.alibaba.druid.sql.ast.expr.SQLMethodInvokeExpr;

public class SQLServerStaticMethodInvokeExpr extends SQLMethodInvokeExpr {
    @Override
    public SQLServerStaticMethodInvokeExpr clone() {
        SQLServerStaticMethodInvokeExpr copy = new SQLServerStaticMethodInvokeExpr();
        cloneTo(copy);
        return copy;
    }
}
