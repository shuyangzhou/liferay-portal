<div class="row">
	<#assign
		image = ''

		title = ''

		description = ''
	/>

	<#if cpCategoryContentDisplayContext.getDefaultImageSrc()??>
		<#assign
			image = cpCategoryContentDisplayContext.getDefaultImageSrc()
		/>
	</#if>

	<#if assetCategory??>
		<#assign
			title = assetCategory.getTitle(locale)

			description = assetCategory.getDescription(locale)
		/>
	</#if>

	<div>
		<img src="${htmlUtil.escapeAttribute(image)}">
	</div>

	<div class="container-fluid container-fluid-max-xl">
		<h1>${htmlUtil.escape(title)}</h1>

		<p>${htmlUtil.stripHtml(description)}</p>
	</div>
</div>