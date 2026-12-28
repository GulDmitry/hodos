<?php

namespace Billing;

class Invoice
{
    public function __construct(public string $number, public int $totalCents)
    {
    }
}
