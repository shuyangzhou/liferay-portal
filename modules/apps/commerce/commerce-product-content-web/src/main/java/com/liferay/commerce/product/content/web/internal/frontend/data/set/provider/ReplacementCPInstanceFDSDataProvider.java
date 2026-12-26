/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.product.content.web.internal.frontend.data.set.provider;

import com.liferay.account.service.AccountEntryService;
import com.liferay.commerce.context.CommerceContext;
import com.liferay.commerce.context.CommerceContextFactory;
import com.liferay.commerce.frontend.helper.ProductHelper;
import com.liferay.commerce.product.content.web.internal.constants.CPContentFDSNames;
import com.liferay.commerce.product.content.web.internal.model.ReplacementSku;
import com.liferay.commerce.product.model.CPDefinition;
import com.liferay.commerce.product.model.CPInstance;
import com.liferay.commerce.product.permission.CommerceProductViewPermission;
import com.liferay.commerce.product.service.CPDefinitionLocalService;
import com.liferay.commerce.product.service.CPInstanceLocalService;
import com.liferay.frontend.data.set.provider.FDSDataProvider;
import com.liferay.frontend.data.set.provider.search.FDSKeywords;
import com.liferay.frontend.data.set.provider.search.FDSPagination;
import com.liferay.petra.function.transform.TransformUtil;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.search.BaseModelSearchResult;
import com.liferay.portal.kernel.search.Sort;
import com.liferay.portal.kernel.security.permission.PermissionThreadLocal;
import com.liferay.portal.kernel.util.LocaleUtil;
import com.liferay.portal.kernel.util.ParamUtil;
import com.liferay.portal.kernel.util.Portal;
import com.liferay.portal.kernel.util.Validator;
import com.liferay.portal.kernel.workflow.WorkflowConstants;

import jakarta.servlet.http.HttpServletRequest;

import java.math.BigDecimal;

import java.util.Collections;
import java.util.List;
import java.util.Locale;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Alessio Antonio Rendina
 */
@Component(
	property = "fds.data.provider.key=" + CPContentFDSNames.REPLACEMENT_CP_INSTANCES,
	service = FDSDataProvider.class
)
public class ReplacementCPInstanceFDSDataProvider
	implements FDSDataProvider<ReplacementSku> {

	@Override
	public List<ReplacementSku> getItems(
			FDSKeywords fdsKeywords, FDSPagination fdsPagination,
			HttpServletRequest httpServletRequest, Sort sort)
		throws PortalException {

		String cpInstanceUuid = ParamUtil.getString(
			httpServletRequest, "cpInstanceUuid");
		long cProductId = ParamUtil.getLong(httpServletRequest, "cProductId");

		if (Validator.isNull(cpInstanceUuid) || (cProductId <= 0)) {
			return Collections.emptyList();
		}

		long commerceAccountId = ParamUtil.getLong(
			httpServletRequest, "commerceAccountId");
		long commerceChannelGroupId = ParamUtil.getLong(
			httpServletRequest, "commerceChannelGroupId");

		_checkPermission(commerceAccountId, commerceChannelGroupId, cProductId);

		long commerceOrderId = ParamUtil.getLong(
			httpServletRequest, "commerceOrderId");

		if (sort == null) {
			sort = new Sort("sku", Sort.STRING_TYPE, false);
		}

		CommerceContext commerceContext = _commerceContextFactory.create(
			commerceAccountId, commerceChannelGroupId, null, commerceOrderId,
			_portal.getCompanyId(httpServletRequest));

		Locale locale = _portal.getLocale(httpServletRequest);

		BaseModelSearchResult<CPInstance> cpInstanceBaseModelSearchResult =
			_cpInstanceLocalService.searchCPInstances(
				_portal.getCompanyId(httpServletRequest), cpInstanceUuid,
				cProductId, fdsKeywords.getKeywords(),
				WorkflowConstants.STATUS_APPROVED,
				fdsPagination.getStartPosition(),
				fdsPagination.getEndPosition(), sort);

		return TransformUtil.transform(
			cpInstanceBaseModelSearchResult.getBaseModels(),
			cpInstance -> {
				CPDefinition cpDefinition = cpInstance.getCPDefinition();

				return new ReplacementSku(
					cpDefinition.getName(LocaleUtil.toLanguageId(locale)),
					_productHelper.getPriceModel(
						cpInstance.getCPInstanceId(), StringPool.BLANK,
						BigDecimal.ONE, StringPool.BLANK, commerceContext,
						locale),
					cpInstance.getCPInstanceId(), cpInstance.getSku());
			});
	}

	@Override
	public int getItemsCount(
			FDSKeywords fdsKeywords, HttpServletRequest httpServletRequest)
		throws PortalException {

		String cpInstanceUuid = ParamUtil.getString(
			httpServletRequest, "cpInstanceUuid");
		long cProductId = ParamUtil.getLong(httpServletRequest, "cProductId");

		if (Validator.isNull(cpInstanceUuid) || (cProductId <= 0)) {
			return 0;
		}

		_checkPermission(
			ParamUtil.getLong(httpServletRequest, "commerceAccountId"),
			ParamUtil.getLong(httpServletRequest, "commerceChannelGroupId"),
			cProductId);

		return _cpInstanceLocalService.searchCPInstancesCount(
			_portal.getCompanyId(httpServletRequest), cpInstanceUuid,
			cProductId, fdsKeywords.getKeywords(),
			WorkflowConstants.STATUS_APPROVED);
	}

	private void _checkPermission(
			long commerceAccountId, long commerceChannelGroupId,
			long cProductId)
		throws PortalException {

		if (commerceAccountId > 0) {
			_accountEntryService.fetchAccountEntry(commerceAccountId);
		}

		CPDefinition cpDefinition =
			_cpDefinitionLocalService.getCPDefinitionByCProductId(cProductId);

		_commerceProductViewPermission.check(
			PermissionThreadLocal.getPermissionChecker(), commerceAccountId,
			commerceChannelGroupId, cpDefinition.getCPDefinitionId());
	}

	@Reference
	private AccountEntryService _accountEntryService;

	@Reference
	private CommerceContextFactory _commerceContextFactory;

	@Reference
	private CommerceProductViewPermission _commerceProductViewPermission;

	@Reference
	private CPDefinitionLocalService _cpDefinitionLocalService;

	@Reference
	private CPInstanceLocalService _cpInstanceLocalService;

	@Reference
	private Portal _portal;

	@Reference
	private ProductHelper _productHelper;

}