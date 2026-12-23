package com.alibaba.druid.sql.dialect.oracle.ast.stmt;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleASTVisitor;

public class OracleAlterSystemKillSessionStatement extends OracleStatementImpl implements OracleAlterStatement {
    private final SQLExpr session;
    private final boolean immediate;

    public OracleAlterSystemKillSessionStatement(SQLExpr session, boolean immediate) {
        this.session = session;
        this.immediate = immediate;
        session.setParent(this);
    }

    public SQLExpr getSession() {
        return session;
    }

    public boolean isImmediate() {
        return immediate;
    }

    @Override
    public void accept0(OracleASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, session);
        }
        visitor.endVisit(this);
    }
}
