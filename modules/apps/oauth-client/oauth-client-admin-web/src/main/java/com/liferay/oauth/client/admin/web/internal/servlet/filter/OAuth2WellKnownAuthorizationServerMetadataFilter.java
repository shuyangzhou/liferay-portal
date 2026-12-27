/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.oauth.client.admin.web.internal.servlet.filter;

import com.liferay.oauth.client.persistence.model.OAuthClientASLocalMetadata;
import com.liferay.oauth.client.persistence.service.OAuthClientASLocalMetadataLocalService;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.util.Portal;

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
		"servlet-filter-name=OAuth 2 Well-Known Authorization Server Metadata Filter",
		"url-pattern=/.well-known/oauth-authorization-server",
		"url-pattern=/.well-known/oauth-authorization-server/*"
	},
	service = Filter.class
)
public class OAuth2WellKnownAuthorizationServerMetadataFilter
	extends BaseOAuth2WellKnownMetadataFilter {

	@Override
	protected String getMetadataJSON(
		long companyId, HttpServletRequest httpServletRequest) {

		OAuthClientASLocalMetadata oAuthClientASLocalMetadata =
			_resolveOAuthClientASLocalMetadata(companyId, httpServletRequest);

		if ((oAuthClientASLocalMetadata == null) ||
			!oAuthClientASLocalMetadata.isLocalWellKnownEnabled()) {

			return null;
		}

		return oAuthClientASLocalMetadata.getOAuthASMetadataJSON();
	}

	private OAuthClientASLocalMetadata _resolveOAuthClientASLocalMetadata(
		long companyId, HttpServletRequest httpServletRequest) {

		String requestURI = httpServletRequest.getRequestURI();

		int index = requestURI.indexOf(_WELL_KNOWN_PATH);

		if (index < 0) {
			return _oAuthClientASLocalMetadataLocalService.
				fetchOAuthClientASLocalMetadata(companyId, true, null);
		}

		String issuerPath = requestURI.substring(
			index + _WELL_KNOWN_PATH.length());

		if (issuerPath.isEmpty() || issuerPath.equals(StringPool.SLASH)) {
			return _oAuthClientASLocalMetadataLocalService.
				fetchOAuthClientASLocalMetadata(companyId, true, null);
		}

		String issuer = _portal.getPortalURL(httpServletRequest) + issuerPath;

		return _oAuthClientASLocalMetadataLocalService.
			fetchOAuthClientASLocalMetadata(companyId, issuer);
	}

	private static final String _WELL_KNOWN_PATH =
		"/.well-known/oauth-authorization-server";

	@Reference
	private OAuthClientASLocalMetadataLocalService
		_oAuthClientASLocalMetadataLocalService;

	@Reference
	private Portal _portal;

}