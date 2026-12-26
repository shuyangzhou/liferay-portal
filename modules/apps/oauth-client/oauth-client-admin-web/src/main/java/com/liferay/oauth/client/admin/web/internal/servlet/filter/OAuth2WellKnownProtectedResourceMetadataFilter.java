/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.oauth.client.admin.web.internal.servlet.filter;

import com.liferay.oauth.client.persistence.model.OAuthClientPRLocalMetadata;
import com.liferay.oauth.client.persistence.service.OAuthClientPRLocalMetadataLocalService;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.util.Portal;
import com.liferay.portal.kernel.util.Validator;

import jakarta.servlet.Filter;
import jakarta.servlet.http.HttpServletRequest;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Jorge García Jiménez
 */
@Component(
	property = {
		"before-filter=Virtual Host Filter", "dispatcher=REQUEST",
		"servlet-context-name=",
		"servlet-filter-name=OAuth 2 Well-Known Protected Resource Metadata Filter",
		"url-pattern=/.well-known/oauth-protected-resource",
		"url-pattern=/.well-known/oauth-protected-resource/*"
	},
	service = Filter.class
)
public class OAuth2WellKnownProtectedResourceMetadataFilter
	extends BaseOAuth2WellKnownMetadataFilter {

	@Override
	protected String getMetadataJSON(
		long companyId, HttpServletRequest httpServletRequest) {

		OAuthClientPRLocalMetadata oAuthClientPRLocalMetadata =
			_fetchOAuthClientPRLocalMetadata(companyId, httpServletRequest);

		if ((oAuthClientPRLocalMetadata == null) ||
			!oAuthClientPRLocalMetadata.isLocalWellKnownEnabled()) {

			return null;
		}

		return oAuthClientPRLocalMetadata.getMetadataJSON();
	}

	private OAuthClientPRLocalMetadata _fetchOAuthClientPRLocalMetadata(
		long companyId, HttpServletRequest httpServletRequest) {

		String requestURI = httpServletRequest.getRequestURI();

		int index = requestURI.indexOf(_WELL_KNOWN_PATH);

		if (index < 0) {
			return _oAuthClientPRLocalMetadataLocalService.
				fetchOAuthClientPRLocalMetadata(companyId, true, null);
		}

		String resourcePath = requestURI.substring(
			index + _WELL_KNOWN_PATH.length());

		if (resourcePath.isEmpty() || resourcePath.equals(StringPool.SLASH)) {
			return _oAuthClientPRLocalMetadataLocalService.
				fetchOAuthClientPRLocalMetadata(companyId, true, null);
		}

		String localWellKnownURI =
			_portal.getPortalURL(httpServletRequest) + requestURI;

		String queryString = httpServletRequest.getQueryString();

		if (Validator.isNotNull(queryString)) {
			localWellKnownURI =
				localWellKnownURI + StringPool.QUESTION + queryString;
		}

		OAuthClientPRLocalMetadata oAuthClientPRLocalMetadata =
			_oAuthClientPRLocalMetadataLocalService.
				fetchOAuthClientPRLocalMetadataByLocalWellKnownURI(
					companyId, localWellKnownURI);

		if ((oAuthClientPRLocalMetadata == null) &&
			localWellKnownURI.endsWith(StringPool.SLASH)) {

			oAuthClientPRLocalMetadata =
				_oAuthClientPRLocalMetadataLocalService.
					fetchOAuthClientPRLocalMetadataByLocalWellKnownURI(
						companyId,
						localWellKnownURI.substring(
							0, localWellKnownURI.length() - 1));
		}

		return oAuthClientPRLocalMetadata;
	}

	private static final String _WELL_KNOWN_PATH =
		"/.well-known/oauth-protected-resource";

	@Reference
	private OAuthClientPRLocalMetadataLocalService
		_oAuthClientPRLocalMetadataLocalService;

	@Reference
	private Portal _portal;

}