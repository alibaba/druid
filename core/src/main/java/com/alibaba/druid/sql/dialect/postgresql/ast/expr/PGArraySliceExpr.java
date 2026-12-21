/*
 * Copyright 1999-2017 Alibaba Group Holding Ltd.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.alibaba.druid.sql.dialect.postgresql.ast.expr;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.dialect.postgresql.visitor.PGASTVisitor;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Bounds of a PostgreSQL array slice. Either bound can be omitted. */
public class PGArraySliceExpr extends PGExprImpl {
    private final SQLExpr lower;
    private final SQLExpr upper;

    public PGArraySliceExpr(SQLExpr lower, SQLExpr upper) {
        this.lower = lower;
        this.upper = upper;
        if (lower != null) {
            lower.setParent(this);
        }
        if (upper != null) {
            upper.setParent(this);
        }
    }

    public SQLExpr getLower() {
        return lower;
    }

    public SQLExpr getUpper() {
        return upper;
    }

    @Override
    public void accept0(PGASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, lower);
            acceptChild(visitor, upper);
        }
        visitor.endVisit(this);
    }

    @Override
    public List<SQLObject> getChildren() {
        List<SQLObject> children = new ArrayList<>(2);
        if (lower != null) {
            children.add(lower);
        }
        if (upper != null) {
            children.add(upper);
        }
        return children;
    }

    @Override
    public PGArraySliceExpr clone() {
        return new PGArraySliceExpr(lower == null ? null : lower.clone(),
                upper == null ? null : upper.clone());
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof PGArraySliceExpr)) {
            return false;
        }
        PGArraySliceExpr other = (PGArraySliceExpr) obj;
        return Objects.equals(lower, other.lower) && Objects.equals(upper, other.upper);
    }

    @Override
    public int hashCode() {
        return Objects.hash(lower, upper);
    }
}
