/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.dynamic.data.mapping.internal.util;

import com.liferay.dynamic.data.mapping.model.DDMStructureTable;
import com.liferay.petra.sql.dsl.DSLFunctionFactoryUtil;
import com.liferay.petra.sql.dsl.expression.Predicate;
import com.liferay.portal.dao.orm.custom.sql.CustomSQL;

/**
 * @author Shuyang Zhou
 */
public class DDMStructurePredicateUtil {

	public static Predicate getPredicate(
		long classNameId, long companyId, CustomSQL customSQL, long[] groupIds,
		String keywords, Predicate permissionWherePredicate) {

		Predicate predicate = DDMStructureTable.INSTANCE.companyId.eq(
			companyId
		).and(
			DDMStructureTable.INSTANCE.classNameId.eq(classNameId)
		).and(
			DDMStructureTable.INSTANCE.type.eq(0)
		).and(
			permissionWherePredicate
		);

		Predicate groupIdsPredicate = null;

		for (long groupId : groupIds) {
			Predicate groupIdPredicate = DDMStructureTable.INSTANCE.groupId.eq(
				groupId);

			if (groupIdsPredicate == null) {
				groupIdsPredicate = groupIdPredicate;
			}
			else {
				groupIdsPredicate = groupIdsPredicate.or(groupIdPredicate);
			}
		}

		if (groupIdsPredicate != null) {
			predicate = predicate.and(groupIdsPredicate.withParentheses());
		}

		Predicate keywordsPredicate = null;

		for (String keyword : customSQL.keywords(keywords, true)) {
			if (keyword == null) {
				continue;
			}

			Predicate keywordPredicate = DSLFunctionFactoryUtil.lower(
				DSLFunctionFactoryUtil.castClobText(
					DDMStructureTable.INSTANCE.name)
			).like(
				keyword
			).or(
				DSLFunctionFactoryUtil.lower(
					DSLFunctionFactoryUtil.castClobText(
						DDMStructureTable.INSTANCE.description)
				).like(
					keyword
				)
			);

			if (keywordsPredicate == null) {
				keywordsPredicate = keywordPredicate;
			}
			else {
				keywordsPredicate = keywordsPredicate.or(keywordPredicate);
			}
		}

		if (keywordsPredicate != null) {
			predicate = predicate.and(keywordsPredicate.withParentheses());
		}

		return predicate;
	}

}