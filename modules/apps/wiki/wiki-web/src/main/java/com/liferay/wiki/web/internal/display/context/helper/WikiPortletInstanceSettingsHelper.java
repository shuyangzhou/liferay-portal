/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.wiki.web.internal.display.context.helper;

import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.ArrayUtil;
import com.liferay.portal.kernel.util.ListUtil;
import com.liferay.wiki.model.WikiNode;
import com.liferay.wiki.model.WikiNodeModel;
import com.liferay.wiki.service.WikiNodeServiceUtil;
import com.liferay.wiki.web.internal.configuration.WikiPortletInstanceConfiguration;
import com.liferay.wiki.web.internal.util.WikiUtil;

import java.util.List;

/**
 * @author Iván Zaera
 */
public class WikiPortletInstanceSettingsHelper {

	public WikiPortletInstanceSettingsHelper(
		WikiRequestHelper wikiRequestHelper) {

		_wikiRequestHelper = wikiRequestHelper;
	}

	public List<String> getAllNodeNames() throws PortalException {
		if (_allNodeNames == null) {
			_populateNodes();
		}

		return _allNodeNames;
	}

	public List<WikiNode> getAllNodes() throws PortalException {
		if (_allNodes == null) {
			_populateNodes();
		}

		return _allNodes;
	}

	public List<WikiNode> getAllPermittedNodes() throws PortalException {
		if (_allPermittedNodes == null) {
			WikiPortletInstanceConfiguration wikiPortletInstanceConfiguration =
				_wikiRequestHelper.getWikiPortletInstanceConfiguration();

			_allPermittedNodes = WikiUtil.getNodes(
				getAllNodes(), wikiPortletInstanceConfiguration.hiddenNodes(),
				_wikiRequestHelper.getPermissionChecker());
		}

		return _allPermittedNodes;
	}

	public String getDisplayStyle() {
		WikiPortletInstanceConfiguration wikiPortletInstanceConfiguration =
			_wikiRequestHelper.getWikiPortletInstanceConfiguration();

		return wikiPortletInstanceConfiguration.displayStyle();
	}

	public long getDisplayStyleGroupId() {
		if (_displayStyleGroupId != 0) {
			return _displayStyleGroupId;
		}

		WikiPortletInstanceConfiguration wikiPortletInstanceConfiguration =
			_wikiRequestHelper.getWikiPortletInstanceConfiguration();

		_displayStyleGroupId =
			wikiPortletInstanceConfiguration.displayStyleGroupId();

		if (_displayStyleGroupId <= 0) {
			ThemeDisplay themeDisplay = _wikiRequestHelper.getThemeDisplay();

			_displayStyleGroupId = themeDisplay.getScopeGroupId();
		}

		return _displayStyleGroupId;
	}

	public String[] getHiddenNodes() {
		WikiPortletInstanceConfiguration wikiPortletInstanceConfiguration =
			_wikiRequestHelper.getWikiPortletInstanceConfiguration();

		return wikiPortletInstanceConfiguration.hiddenNodes();
	}

	public String[] getVisibleNodeNames() throws PortalException {
		if (_visibleNodeNames == null) {
			_populateNodes();
		}

		return _visibleNodeNames;
	}

	public boolean isEnableCommentRatings() {
		WikiPortletInstanceConfiguration wikiPortletInstanceConfiguration =
			_wikiRequestHelper.getWikiPortletInstanceConfiguration();

		return wikiPortletInstanceConfiguration.enableCommentRatings();
	}

	public boolean isEnableComments() {
		WikiPortletInstanceConfiguration wikiPortletInstanceConfiguration =
			_wikiRequestHelper.getWikiPortletInstanceConfiguration();

		return wikiPortletInstanceConfiguration.enableComments();
	}

	public boolean isEnableHighlighting() {
		WikiPortletInstanceConfiguration wikiPortletInstanceConfiguration =
			_wikiRequestHelper.getWikiPortletInstanceConfiguration();

		return wikiPortletInstanceConfiguration.enableHighlighting();
	}

	public boolean isEnablePageRatings() {
		WikiPortletInstanceConfiguration wikiPortletInstanceConfiguration =
			_wikiRequestHelper.getWikiPortletInstanceConfiguration();

		return wikiPortletInstanceConfiguration.enablePageRatings();
	}

	public boolean isEnableRelatedAssets() {
		WikiPortletInstanceConfiguration wikiPortletInstanceConfiguration =
			_wikiRequestHelper.getWikiPortletInstanceConfiguration();

		return wikiPortletInstanceConfiguration.enableRelatedAssets();
	}

	private void _populateNodes() throws PortalException {
		_allNodes = WikiNodeServiceUtil.getNodes(
			_wikiRequestHelper.getScopeGroupId());

		_allNodeNames = ListUtil.toList(_allNodes, WikiNodeModel::getName);

		WikiPortletInstanceConfiguration wikiPortletInstanceConfiguration =
			_wikiRequestHelper.getWikiPortletInstanceConfiguration();

		_visibleNodeNames = wikiPortletInstanceConfiguration.visibleNodes();

		if (ArrayUtil.isNotEmpty(_visibleNodeNames)) {
			_allNodes = WikiUtil.orderNodes(_allNodes, _visibleNodeNames);
		}
		else {
			_visibleNodeNames = _allNodeNames.toArray(new String[0]);
		}
	}

	private List<String> _allNodeNames;
	private List<WikiNode> _allNodes;
	private List<WikiNode> _allPermittedNodes;
	private long _displayStyleGroupId;
	private String[] _visibleNodeNames;
	private final WikiRequestHelper _wikiRequestHelper;

}