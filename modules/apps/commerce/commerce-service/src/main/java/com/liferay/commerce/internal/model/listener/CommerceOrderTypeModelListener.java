/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.internal.model.listener;

import com.liferay.commerce.model.CommerceOrder;
import com.liferay.commerce.model.CommerceOrderType;
import com.liferay.portal.kernel.dao.orm.IndexableActionableDynamicQuery;
import com.liferay.portal.kernel.dao.orm.Property;
import com.liferay.portal.kernel.dao.orm.PropertyFactoryUtil;
import com.liferay.portal.kernel.exception.ModelListenerException;
import com.liferay.portal.kernel.model.BaseModelListener;
import com.liferay.portal.kernel.model.ModelListener;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.portal.search.indexer.IndexerDocumentBuilder;
import com.liferay.portal.search.indexer.IndexerWriter;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Shuyang Zhou
 */
@Component(service = ModelListener.class)
public class CommerceOrderTypeModelListener
	extends BaseModelListener<CommerceOrderType> {

	@Override
	public void onAfterUpdate(
			CommerceOrderType originalCommerceOrderType,
			CommerceOrderType commerceOrderType)
		throws ModelListenerException {

		if (StringUtil.equals(
				originalCommerceOrderType.getExternalReferenceCode(),
				commerceOrderType.getExternalReferenceCode()) &&
			StringUtil.equals(
				originalCommerceOrderType.getName(),
				commerceOrderType.getName())) {

			return;
		}

		IndexableActionableDynamicQuery indexableActionableDynamicQuery =
			_indexerWriter.getIndexableActionableDynamicQuery();

		indexableActionableDynamicQuery.setAddCriteriaMethod(
			dynamicQuery -> {
				Property commerceOrderTypeIdProperty =
					PropertyFactoryUtil.forName("commerceOrderTypeId");

				dynamicQuery.add(
					commerceOrderTypeIdProperty.eq(
						commerceOrderType.getCommerceOrderTypeId()));
			});
		indexableActionableDynamicQuery.setCompanyId(
			commerceOrderType.getCompanyId());
		indexableActionableDynamicQuery.setPerformActionMethod(
			_indexerDocumentBuilder::getDocument);

		indexableActionableDynamicQuery.performActions();
	}

	@Reference(
		target = "(indexer.class.name=com.liferay.commerce.model.CommerceOrder)"
	)
	private IndexerDocumentBuilder _indexerDocumentBuilder;

	@Reference(
		target = "(indexer.class.name=com.liferay.commerce.model.CommerceOrder)"
	)
	private IndexerWriter<CommerceOrder> _indexerWriter;

}