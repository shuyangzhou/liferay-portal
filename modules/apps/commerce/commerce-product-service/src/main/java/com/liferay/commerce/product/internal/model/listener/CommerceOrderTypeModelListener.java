/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.product.internal.model.listener;

import com.liferay.commerce.model.CommerceOrderType;
import com.liferay.commerce.product.model.CPConfigurationListRel;
import com.liferay.commerce.product.model.CPConfigurationListRelTable;
import com.liferay.commerce.product.service.CPConfigurationListRelLocalService;
import com.liferay.petra.sql.dsl.DSLQueryFactoryUtil;
import com.liferay.portal.kernel.exception.ModelListenerException;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.model.BaseModelListener;
import com.liferay.portal.kernel.model.ModelListener;
import com.liferay.portal.kernel.service.ClassNameLocalService;

import java.util.List;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Shuyang Zhou
 */
@Component(service = ModelListener.class)
public class CommerceOrderTypeModelListener
	extends BaseModelListener<CommerceOrderType> {

	@Override
	public void onBeforeRemove(CommerceOrderType commerceOrderType)
		throws ModelListenerException {

		List<CPConfigurationListRel> cpConfigurationListRels =
			_cpConfigurationListRelLocalService.dslQuery(
				DSLQueryFactoryUtil.select(
					CPConfigurationListRelTable.INSTANCE
				).from(
					CPConfigurationListRelTable.INSTANCE
				).where(
					CPConfigurationListRelTable.INSTANCE.classNameId.eq(
						_classNameLocalService.getClassNameId(
							CommerceOrderType.class)
					).and(
						CPConfigurationListRelTable.INSTANCE.classPK.eq(
							commerceOrderType.getCommerceOrderTypeId())
					)
				));

		try {
			for (CPConfigurationListRel cpConfigurationListRel :
					cpConfigurationListRels) {

				_cpConfigurationListRelLocalService.
					deleteCPConfigurationListRel(cpConfigurationListRel);
			}
		}
		catch (PortalException portalException) {
			throw new ModelListenerException(portalException);
		}
	}

	@Reference
	private ClassNameLocalService _classNameLocalService;

	@Reference
	private CPConfigurationListRelLocalService
		_cpConfigurationListRelLocalService;

}