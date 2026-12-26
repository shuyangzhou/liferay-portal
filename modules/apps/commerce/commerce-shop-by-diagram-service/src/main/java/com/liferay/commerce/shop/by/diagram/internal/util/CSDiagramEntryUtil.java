/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.shop.by.diagram.internal.util;

import com.liferay.commerce.product.model.CPDefinitionTable;
import com.liferay.commerce.shop.by.diagram.model.CSDiagramEntryTable;
import com.liferay.petra.sql.dsl.query.FromStep;
import com.liferay.petra.sql.dsl.query.GroupByStep;
import com.liferay.portal.kernel.workflow.WorkflowConstants;

/**
 * @author Shuyang Zhou
 */
public class CSDiagramEntryUtil {

	public static GroupByStep getGroupByStep(
		FromStep fromStep, long cProductId) {

		return fromStep.from(
			CSDiagramEntryTable.INSTANCE
		).innerJoinON(
			CPDefinitionTable.INSTANCE,
			CPDefinitionTable.INSTANCE.CPDefinitionId.eq(
				CSDiagramEntryTable.INSTANCE.CPDefinitionId)
		).where(
			CSDiagramEntryTable.INSTANCE.CProductId.eq(
				cProductId
			).and(
				CPDefinitionTable.INSTANCE.published.eq(true)
			).and(
				CPDefinitionTable.INSTANCE.status.eq(
					WorkflowConstants.STATUS_APPROVED)
			)
		);
	}

}