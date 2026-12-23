package com.alibaba.druid.sql.dialect.oracle.ast.stmt;

import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleASTVisitor;

public class OracleAlterUserAccountStatement extends OracleStatementImpl implements OracleAlterStatement {
    private final SQLName user;
    private final boolean locked;

    public OracleAlterUserAccountStatement(SQLName user, boolean locked) {
        this.user = user;
        this.locked = locked;
        user.setParent(this);
    }

    public SQLName getUser() {
        return user;
    }

    public boolean isLocked() {
        return locked;
    }

    @Override
    public void accept0(OracleASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, user);
        }
        visitor.endVisit(this);
    }
}
