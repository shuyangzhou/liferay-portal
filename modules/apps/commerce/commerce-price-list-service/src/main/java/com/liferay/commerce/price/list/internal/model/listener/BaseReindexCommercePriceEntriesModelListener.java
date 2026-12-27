/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.price.list.internal.model.listener;

import com.liferay.commerce.price.list.model.CommercePriceEntry;
import com.liferay.commerce.price.list.model.CommercePriceEntryTable;
import com.liferay.commerce.price.list.service.CommercePriceEntryLocalService;
import com.liferay.commerce.product.model.CPInstanceTable;
import com.liferay.petra.sql.dsl.DSLQueryFactoryUtil;
import com.liferay.petra.sql.dsl.expression.Predicate;
import com.liferay.portal.kernel.exception.ModelListenerException;
import com.liferay.portal.kernel.model.BaseModel;
import com.liferay.portal.kernel.model.BaseModelListener;
import com.liferay.portal.kernel.search.Indexer;
import com.liferay.portal.kernel.search.IndexerRegistryUtil;
import com.liferay.portal.kernel.search.SearchException;

import java.util.List;

import org.osgi.service.component.annotations.Reference;

/**
 * @author Shuyang Zhou
 */
public abstract class BaseReindexCommercePriceEntriesModelListener
	<T extends BaseModel<T>>
		extends BaseModelListener<T> {

	protected void reindexCommercePriceEntries(long cpDefinitionId) {
		reindexCommercePriceEntries(
			CommercePriceEntryTable.INSTANCE.CPInstanceUuid.in(
				DSLQueryFactoryUtil.select(
					CPInstanceTable.INSTANCE.CPInstanceUuid
				).from(
					CPInstanceTable.INSTANCE
				).where(
					CPInstanceTable.INSTANCE.CPDefinitionId.eq(cpDefinitionId)
				)));
	}

	protected void reindexCommercePriceEntries(Predicate predicate) {
		try {
			Indexer<CommercePriceEntry> indexer =
				IndexerRegistryUtil.nullSafeGetIndexer(
					CommercePriceEntry.class);

			indexer.reindex(
				commercePriceEntryLocalService.
					<List<CommercePriceEntry>>dslQuery(
						DSLQueryFactoryUtil.select(
							CommercePriceEntryTable.INSTANCE
						).from(
							CommercePriceEntryTable.INSTANCE
						).where(
							predicate
						)));
		}
		catch (SearchException searchException) {
			throw new ModelListenerException(searchException);
		}
	}

	@Reference
	protected CommercePriceEntryLocalService commercePriceEntryLocalService;

}